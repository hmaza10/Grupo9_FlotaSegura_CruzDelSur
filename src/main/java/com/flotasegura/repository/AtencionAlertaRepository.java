package com.flotasegura.repository;

import com.flotasegura.entities.AtencionAlerta;
import com.flotasegura.entities.enums.EstadoAlerta;
import com.flotasegura.entities.enums.ResultadoAtencion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.Optional;

public interface AtencionAlertaRepository extends JpaRepository<AtencionAlerta, Long> {
    boolean existsByAlerta_IdAlerta(Long idAlerta);

    Optional<AtencionAlerta> findByAlerta_IdAlerta(Long idAlerta);

    Page<AtencionAlerta> findAllByOrderByFechaAtencionDesc(Pageable pageable);

    Page<AtencionAlerta> findByResultadoOrderByFechaAtencionDesc(ResultadoAtencion resultado, Pageable pageable);

    Page<AtencionAlerta> findByOperador_IdUsuario(Integer idUsuario, Pageable pageable);

    Page<AtencionAlerta> findBySupervisorEscalado_EmailOrderByFechaEscalamientoDesc(String email, Pageable pageable);

    long countBySupervisorEscalado_EmailAndAlerta_Estado(String email, EstadoAlerta estado);

    long countBySupervisorEscalado_EmailAndFechaEscalamientoGreaterThanEqual(String email, LocalDateTime desde);

    Page<AtencionAlerta> findBySupervisorEscalado_EmailAndAlerta_EstadoOrderByFechaEscalamientoDesc(String email, EstadoAlerta estado, Pageable pageable);
}
