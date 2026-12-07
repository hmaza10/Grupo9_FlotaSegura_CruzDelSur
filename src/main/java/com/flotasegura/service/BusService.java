package com.flotasegura.service;

import com.flotasegura.entities.Bus;
import com.flotasegura.entities.Conductor;
import com.flotasegura.entities.enums.EstadoBus;
import com.flotasegura.exception.ApiException;
import com.flotasegura.repository.BusRepository;
import com.flotasegura.repository.ConductorRepository;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

@Service
public class BusService {

    private static final Pattern PLACA = Pattern.compile("[A-Z0-9]{3}-[A-Z0-9]{3}");

    private final BusRepository busRepository;
    private final ConductorRepository conductorRepository;

    public BusService(BusRepository busRepository, ConductorRepository conductorRepository) {
        this.busRepository = busRepository;
        this.conductorRepository = conductorRepository;
    }

    public List<Bus> listarActivos() {
        return busRepository.findByEstado(EstadoBus.ACTIVO);
    }

    public Page<Bus> listarPaginado(int page, int size, String criterio, String texto, String estado) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.max(1, Math.min(size, 50)),
                Sort.by("idBus").ascending());
        boolean hayTexto = texto != null && !texto.isBlank();
        switch (criterio == null ? "" : criterio) {
            case "estado":
                if (estado != null && !estado.isBlank()) {
                    return busRepository.findByEstado(parsearEstado(estado), pageable);
                }
                break;
            case "marca":
                if (hayTexto) {
                    return busRepository.findByMarcaContainingIgnoreCase(texto.trim(), pageable);
                }
                break;
            case "placa":
            default:
                if (hayTexto) {
                    return busRepository.findByPlacaContainingIgnoreCase(texto.trim(), pageable);
                }
                break;
        }
        return busRepository.findAll(pageable);
    }

    public Bus obtener(Integer id) {
        return busRepository.findById(id).orElseThrow(() -> ApiException.noEncontrado("El bus no existe"));
    }

    public Bus obtenerPorPlaca(String placa) {
        return busRepository.findByPlaca(placa.trim().toUpperCase(Locale.ROOT))
                .orElseThrow(() -> ApiException.noEncontrado("No existe un bus con esa placa"));
    }

    @Transactional
    public Bus crear(Bus bus) {
        validar(bus, null);
        Conductor conductor = buscarConductor(bus, null);
        bus.setIdBus(null);
        bus.setPlaca(bus.getPlaca().trim().toUpperCase(Locale.ROOT));
        bus.setMarca(bus.getMarca().trim());
        bus.setModelo(bus.getModelo().trim());
        bus.setConductor(conductor);
        bus.setEstado(conductor != null ? EstadoBus.ACTIVO : EstadoBus.INACTIVO);
        return busRepository.save(bus);
    }

    @Transactional
    public Bus actualizar(Integer id, Bus datos) {
        validar(datos, id);
        Conductor conductor = buscarConductor(datos, id);
        Bus bus = obtener(id);
        bus.setPlaca(datos.getPlaca().trim().toUpperCase(Locale.ROOT));
        bus.setMarca(datos.getMarca().trim());
        bus.setModelo(datos.getModelo().trim());
        bus.setNumeroAsientos(datos.getNumeroAsientos());
        bus.setConductor(conductor);
        if (conductor == null && bus.getEstado() == EstadoBus.ACTIVO) {
            bus.setEstado(EstadoBus.INACTIVO);
        }
        return busRepository.save(bus);
    }

    @Transactional
    public Bus cambiarEstado(Integer id, String estadoNuevo) {
        Bus bus = obtener(id);
        EstadoBus nuevo = parsearEstado(estadoNuevo);
        if (nuevo == bus.getEstado()) {
            throw ApiException.conflicto("El bus ya esta " + nuevo);
        }
        if (nuevo == EstadoBus.ACTIVO && bus.getConductor() == null) {
            throw ApiException.conflicto("Asigna un conductor al bus antes de activarlo");
        }
        bus.setEstado(nuevo);
        return busRepository.save(bus);
    }

    private void validar(Bus bus, Integer idActual) {
        if (bus.getPlaca() == null || bus.getPlaca().isBlank()) {
            throw invalido("placa", "La placa es obligatoria");
        }
        String placa = bus.getPlaca().trim().toUpperCase(Locale.ROOT);
        if (!PLACA.matcher(placa).matches()) {
            throw invalido("placa", "La placa debe tener el formato ABC-123");
        }
        if (bus.getMarca() == null || bus.getMarca().isBlank()) {
            throw invalido("marca", "La marca es obligatoria");
        }
        if (bus.getModelo() == null || bus.getModelo().isBlank()) {
            throw invalido("modelo", "El modelo es obligatorio");
        }
        if (bus.getNumeroAsientos() == null || bus.getNumeroAsientos() < 1 || bus.getNumeroAsientos() > 80) {
            throw invalido("numeroAsientos", "El número de asientos debe estar entre 1 y 80");
        }
        boolean repetida = idActual == null
                ? busRepository.existsByPlaca(placa)
                : busRepository.existsByPlacaAndIdBusNot(placa, idActual);
        if (repetida) {
            throw invalido("placa", "Ya existe un bus con esa placa");
        }
    }

    private Conductor buscarConductor(Bus bus, Integer idBusActual) {
        if (bus.getConductor() == null || bus.getConductor().getIdConductor() == null) {
            return null;
        }
        Integer idConductor = bus.getConductor().getIdConductor();
        Conductor conductor = conductorRepository.findById(idConductor).orElse(null);
        if (conductor == null || !Boolean.TRUE.equals(conductor.getActivo())) {
            throw invalido("conductor", "El conductor no existe o esta inactivo");
        }
        boolean ocupado = busRepository.findByConductor_IdConductor(idConductor).stream()
                .anyMatch(b -> !b.getIdBus().equals(idBusActual));
        if (ocupado) {
            throw invalido("conductor", "El conductor ya esta asignado a otro bus");
        }
        return conductor;
    }

    private EstadoBus parsearEstado(String texto) {
        try {
            return EstadoBus.valueOf(texto.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw invalido("estado", "Estado inválido. Use ACTIVO, MANTENIMIENTO o INACTIVO");
        }
    }

    private ApiException invalido(String campo, String mensaje) {
        return ApiException.validacion(Map.of(campo, mensaje));
    }
}
