package com.flotasegura.service;

import com.flotasegura.entities.Conductor;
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
public class ConductorService {

    private static final Pattern DNI = Pattern.compile("\\d{8}");
    private static final Pattern LICENCIA = Pattern.compile("[A-Za-z]\\d{8}");
    private static final Pattern TELEFONO = Pattern.compile("9\\d{8}");

    private final ConductorRepository conductorRepository;
    private final BusRepository busRepository;

    public ConductorService(ConductorRepository conductorRepository, BusRepository busRepository) {
        this.conductorRepository = conductorRepository;
        this.busRepository = busRepository;
    }

    public List<Conductor> listarActivos() {
        return conductorRepository.findByActivoTrue();
    }

    public Page<Conductor> listarPaginado(int page, int size, String texto) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.max(1, Math.min(size, 50)),
                Sort.by("idConductor").ascending());
        if (texto != null && !texto.isBlank()) {
            String t = texto.trim();
            return conductorRepository.findByApellidosContainingIgnoreCaseOrDniContaining(t, t, pageable);
        }
        return conductorRepository.findAll(pageable);
    }

    public Conductor obtener(Integer id) {
        return conductorRepository.findById(id).orElseThrow(() -> ApiException.noEncontrado("El conductor no existe"));
    }

    @Transactional
    public Conductor crear(Conductor conductor) {
        validar(conductor, null);
        conductor.setIdConductor(null);
        normalizar(conductor);
        conductor.setActivo(true);
        return conductorRepository.save(conductor);
    }

    @Transactional
    public Conductor actualizar(Integer id, Conductor datos) {
        validar(datos, id);
        Conductor conductor = obtener(id);
        conductor.setNombres(datos.getNombres().trim());
        conductor.setApellidos(datos.getApellidos().trim());
        conductor.setDni(datos.getDni().trim());
        conductor.setLicencia(datos.getLicencia().trim().toUpperCase(Locale.ROOT));
        conductor.setTelefono(datos.getTelefono().trim());
        return conductorRepository.save(conductor);
    }

    @Transactional
    public Conductor desactivar(Integer id) {
        Conductor conductor = obtener(id);
        if (!busRepository.findByConductor_IdConductor(id).isEmpty()) {
            throw ApiException.conflicto("El conductor esta asignado a un bus. Reasignelo antes de desactivarlo");
        }
        conductor.setActivo(false);
        return conductorRepository.save(conductor);
    }

    @Transactional
    public Conductor activar(Integer id) {
        Conductor conductor = obtener(id);
        conductor.setActivo(true);
        return conductorRepository.save(conductor);
    }

    private void normalizar(Conductor c) {
        c.setNombres(c.getNombres().trim());
        c.setApellidos(c.getApellidos().trim());
        c.setDni(c.getDni().trim());
        c.setLicencia(c.getLicencia().trim().toUpperCase(Locale.ROOT));
        c.setTelefono(c.getTelefono().trim());
    }

    private void validar(Conductor c, Integer idActual) {
        if (c.getNombres() == null || c.getNombres().isBlank()) {
            throw invalido("nombres", "Los nombres son obligatorios");
        }
        if (c.getApellidos() == null || c.getApellidos().isBlank()) {
            throw invalido("apellidos", "Los apellidos son obligatorios");
        }
        if (c.getDni() == null || !DNI.matcher(c.getDni().trim()).matches()) {
            throw invalido("dni", "El DNI debe tener 8 dígitos");
        }
        if (c.getLicencia() == null || !LICENCIA.matcher(c.getLicencia().trim()).matches()) {
            throw invalido("licencia", "La licencia debe tener una letra seguida de 8 dígitos");
        }
        if (c.getTelefono() == null || !TELEFONO.matcher(c.getTelefono().trim()).matches()) {
            throw invalido("telefono", "El teléfono debe tener 9 dígitos y empezar con 9");
        }
        String dni = c.getDni().trim();
        String licencia = c.getLicencia().trim().toUpperCase(Locale.ROOT);
        boolean dniRepetido = idActual == null
                ? conductorRepository.existsByDni(dni)
                : conductorRepository.existsByDniAndIdConductorNot(dni, idActual);
        if (dniRepetido) {
            throw invalido("dni", "Ya existe un conductor con ese DNI");
        }
        boolean licenciaRepetida = idActual == null
                ? conductorRepository.existsByLicencia(licencia)
                : conductorRepository.existsByLicenciaAndIdConductorNot(licencia, idActual);
        if (licenciaRepetida) {
            throw invalido("licencia", "Ya existe un conductor con esa licencia");
        }
    }

    private ApiException invalido(String campo, String mensaje) {
        return ApiException.validacion(Map.of(campo, mensaje));
    }
}
