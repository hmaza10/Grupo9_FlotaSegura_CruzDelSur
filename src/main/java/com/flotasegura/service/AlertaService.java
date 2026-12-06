package com.flotasegura.service;

import com.flotasegura.entities.Alerta;
import com.flotasegura.entities.Lectura;
import com.flotasegura.entities.enums.EstadoAlerta;
import com.flotasegura.entities.enums.TipoAlerta;
import com.flotasegura.exception.ApiException;
import com.flotasegura.repository.AlertaRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class AlertaService {

    private final AlertaRepository alertaRepository;
    private final double velocidadMaxima;
    private final int frenadasMaximas;
    private final int minutosEscalamiento;

    public AlertaService(AlertaRepository alertaRepository,
                         @Value("${flotasegura.alerta.velocidad-maxima}") double velocidadMaxima,
                         @Value("${flotasegura.alerta.frenadas-maximas:3}") int frenadasMaximas,
                         @Value("${flotasegura.alerta.minutos-escalamiento}") int minutosEscalamiento) {
        this.alertaRepository = alertaRepository;
        this.velocidadMaxima = velocidadMaxima;
        this.frenadasMaximas = frenadasMaximas;
        this.minutosEscalamiento = minutosEscalamiento;
    }

    @Transactional
    public List<Alerta> evaluar(Lectura lectura) {
        List<Alerta> generadas = new ArrayList<>();

        if (lectura.getVelocidad() > velocidadMaxima) {
            crearAlerta(lectura, TipoAlerta.EXCESO_VELOCIDAD, lectura.getVelocidad(), velocidadMaxima, generadas);
        }
        int frenadas = lectura.getFrenadasBruscas() == null ? 0 : lectura.getFrenadasBruscas();
        if (frenadas >= frenadasMaximas) {
            crearAlerta(lectura, TipoAlerta.FRENADA_BRUSCA, (double) frenadas, (double) frenadasMaximas, generadas);
        }
        return generadas;
    }

    public Page<Alerta> listarPaginado(int page, int size, String estado, Integer idBus) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.max(1, Math.min(size, 50)));
        if (idBus != null) {
            return alertaRepository.findByBus_IdBusOrderByFechaGeneracionDesc(idBus, pageable);
        }
        if (estado != null && !estado.isBlank()) {
            return alertaRepository.findByEstadoOrderByFechaGeneracionDesc(parsearEstado(estado), pageable);
        }
        return alertaRepository.findAllByOrderByFechaGeneracionDesc(pageable);
    }

    public Alerta obtener(Long id) {
        return alertaRepository.findById(id).orElseThrow(() -> ApiException.noEncontrado("La alerta no existe"));
    }

    public Map<String, Long> resumen() {
        Map<String, Long> resumen = new LinkedHashMap<>();
        resumen.put("pendientes", alertaRepository.countByEstado(EstadoAlerta.PENDIENTE));
        resumen.put("enEspera", alertaRepository.countByEstado(EstadoAlerta.EN_ESPERA));
        resumen.put("atendidas", alertaRepository.countByEstado(EstadoAlerta.ATENDIDA));
        resumen.put("escaladas", alertaRepository.countByEstado(EstadoAlerta.ESCALADA)
                + alertaRepository.countByEstado(EstadoAlerta.RESUELTA));
        return resumen;
    }

    public Map<String, Object> configuracion() {
        Map<String, Object> config = new LinkedHashMap<>();
        config.put("velocidadMaxima", velocidadMaxima);
        config.put("frenadasMaximas", frenadasMaximas);
        config.put("minutosEscalamiento", minutosEscalamiento);
        return config;
    }

    private void crearAlerta(Lectura lectura, TipoAlerta tipo, Double valor, Double limite, List<Alerta> generadas) {
        if (alertaRepository.existsByLectura_IdLecturaAndTipo(lectura.getIdLectura(), tipo)) {
            return;
        }
        Alerta alerta = new Alerta();
        alerta.setBus(lectura.getBus());
        alerta.setConductor(lectura.getBus().getConductor());
        alerta.setLectura(lectura);
        alerta.setTipo(tipo);
        alerta.setValorRegistrado(valor);
        alerta.setLimiteAplicado(limite);
        alerta.setEstado(EstadoAlerta.PENDIENTE);
        generadas.add(alertaRepository.save(alerta));
    }

    private EstadoAlerta parsearEstado(String texto) {
        try {
            return EstadoAlerta.valueOf(texto.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw ApiException.validacion(Map.of("estado",
                    "Estado inválido. Use PENDIENTE, EN_ESPERA, ATENDIDA, ESCALADA o RESUELTA"));
        }
    }
}