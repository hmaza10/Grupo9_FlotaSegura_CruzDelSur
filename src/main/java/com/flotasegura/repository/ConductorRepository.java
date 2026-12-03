package com.flotasegura.repository;

import com.flotasegura.entities.Conductor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ConductorRepository extends JpaRepository<Conductor, Integer> {
    Optional<Conductor> findByDni(String dni);

    boolean existsByDni(String dni);

    boolean existsByLicencia(String licencia);

    boolean existsByDniAndIdConductorNot(String dni, Integer idConductor);

    boolean existsByLicenciaAndIdConductorNot(String licencia, Integer idConductor);

    List<Conductor> findByActivoTrue();

    Page<Conductor> findByActivoTrue(Pageable pageable);

    Page<Conductor> findByApellidosContainingIgnoreCaseOrDniContaining(String apellidos, String dni, Pageable pageable);
}
