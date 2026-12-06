package com.flotasegura.repository;

import com.flotasegura.entities.AtencionAlerta;
import com.flotasegura.entities.enums.ResultadoAtencion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AtencionAlertaRepository extends JpaRepository<AtencionAlerta, Long> {
    boolean existsByAlerta_IdAlerta(Long idAlerta);

    Optional<AtencionAlerta> findByAlerta_IdAlerta(Long idAlerta);

    Page<AtencionAlerta> findAllByOrderByFechaAtencionDesc(Pageable pageable);

    Page<AtencionAlerta> findByResultadoOrderByFechaAtencionDesc(ResultadoAtencion resultado, Pageable pageable);

    Page<AtencionAlerta> findByOperador_IdUsuario(Integer idUsuario, Pageable pageable);
}
