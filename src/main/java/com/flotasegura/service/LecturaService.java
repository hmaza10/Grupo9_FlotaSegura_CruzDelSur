package com.flotasegura.service;

import com.flotasegura.dto.LecturaRequest;
import com.flotasegura.entities.Bus;
import com.flotasegura.entities.Lectura;
import com.flotasegura.entities.enums.EstadoBus;
import com.flotasegura.exception.ApiException;
import com.flotasegura.repository.BusRepository;
import com.flotasegura.repository.LecturaRepository;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

@Service
public class LecturaService {

    private static final ZoneId LIMA = ZoneId.of("America/Lima");
    private static final Pattern PLACA = Pattern.compile("[A-Z0-9]{3}-[A-Z0-9]{3}");

    private final LecturaRepository lecturaRepository;
    private final BusRepository busRepository;
    private final AlertaService alertaService;

    public LecturaService(LecturaRepository lecturaRepository, BusRepository busRepository,
                          AlertaService alertaService) {
        this.lecturaRepository = lecturaRepository;
        this.busRepository = busRepository;
        this.alertaService = alertaService;
    }

    @Transactional
    public Lectura registrar(LecturaRequest datos) {
        validar(datos);

        String placa = datos.getPlaca().trim().toUpperCase(Locale.ROOT);
        Bus bus = busRepository.findByPlaca(placa)
                .orElseThrow(() -> ApiException.noEncontrado("No existe un bus con la placa " + placa));
        if (bus.getEstado() != EstadoBus.ACTIVO) {
            throw ApiException.conflicto("El bus " + placa + " no esta activo");
        }
        if (lecturaRepository.existsByBus_IdBusAndFechaHora(bus.getIdBus(), datos.getFechaHora())) {
            throw ApiException.conflicto("Esa lectura ya fue registrada");
        }

        Lectura lectura = new Lectura();
        lectura.setBus(bus);
        lectura.setLatitud(datos.getLatitud());
        lectura.setLongitud(datos.getLongitud());
        lectura.setVelocidad(datos.getVelocidad());
        lectura.setFrenadasBruscas(datos.getFrenadasBruscas() == null ? 0 : datos.getFrenadasBruscas());
        lectura.setFechaHora(datos.getFechaHora());
        Lectura guardada = lecturaRepository.save(lectura);

        alertaService.evaluar(guardada);
        return guardada;
    }

    public List<Lectura> flota() {
        return lecturaRepository.ultimasLecturasPorBus();
    }

    public Lectura ultimaDelBus(Integer idBus) {
        buscarBus(idBus);
        return lecturaRepository.findFirstByBus_IdBusOrderByFechaHoraDesc(idBus)
                .orElseThrow(() -> ApiException.noEncontrado("El bus aun no tiene lecturas"));
    }

    public Page<Lectura> historial(Integer idBus, int page, int size) {
        buscarBus(idBus);
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.max(1, Math.min(size, 50)));
        return lecturaRepository.findByBus_IdBusOrderByFechaHoraDesc(idBus, pageable);
    }

    public List<Lectura> porRango(Integer idBus, LocalDateTime desde, LocalDateTime hasta) {
        buscarBus(idBus);
        if (desde == null || hasta == null) {
            throw invalido("rango", "Debe indicar la fecha inicial y la final");
        }
        if (desde.isAfter(hasta)) {
            throw invalido("hasta", "La fecha final no puede ser anterior a la inicial");
        }
        return lecturaRepository.findByBus_IdBusAndFechaHoraBetweenOrderByFechaHoraAsc(idBus, desde, hasta);
    }

    private void buscarBus(Integer idBus) {
        if (!busRepository.existsById(idBus)) {
            throw ApiException.noEncontrado("El bus no existe");
        }
    }

    private void validar(LecturaRequest d) {
        if (d.getPlaca() == null || d.getPlaca().isBlank()) {
            throw invalido("placa", "La placa es obligatoria");
        }
        if (!PLACA.matcher(d.getPlaca().trim().toUpperCase(Locale.ROOT)).matches()) {
            throw invalido("placa", "La placa debe tener el formato ABC-123");
        }
        if (d.getLatitud() == null || d.getLatitud() < -90 || d.getLatitud() > 90) {
            throw invalido("latitud", "La latitud debe estar entre -90 y 90");
        }
        if (d.getLongitud() == null || d.getLongitud() < -180 || d.getLongitud() > 180) {
            throw invalido("longitud", "La longitud debe estar entre -180 y 180");
        }
        if (d.getVelocidad() == null || d.getVelocidad() < 0 || d.getVelocidad() > 200) {
            throw invalido("velocidad", "La velocidad debe estar entre 0 y 200 km/h");
        }
        if (d.getFrenadasBruscas() != null && d.getFrenadasBruscas() < 0) {
            throw invalido("frenadasBruscas", "Las frenadas no pueden ser negativas");
        }
        if (d.getFechaHora() == null) {
            throw invalido("fechaHora", "La fecha y hora de la lectura es obligatoria");
        }
        if (d.getFechaHora().isAfter(LocalDateTime.now(LIMA).plusMinutes(5))) {
            throw invalido("fechaHora", "La fecha y hora de la lectura no puede estar en el futuro");
        }
    }

    private ApiException invalido(String campo, String mensaje) {
        return ApiException.validacion(Map.of(campo, mensaje));
    }
}
