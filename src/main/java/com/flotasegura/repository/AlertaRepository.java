package com.flotasegura.repository;

import com.flotasegura.entities.Alerta;
import com.flotasegura.entities.enums.EstadoAlerta;
import com.flotasegura.entities.enums.TipoAlerta;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface AlertaRepository extends JpaRepository<Alerta, Long> {
    boolean existsByLectura_IdLecturaAndTipo(Long idLectura, TipoAlerta tipo);

    List<Alerta> findByEstado(EstadoAlerta estado);

    Page<Alerta> findByEstadoOrderByFechaGeneracionDesc(EstadoAlerta estado, Pageable pageable);

    Page<Alerta> findAllByOrderByFechaGeneracionDesc(Pageable pageable);

    Page<Alerta> findByBus_IdBusOrderByFechaGeneracionDesc(Integer idBus, Pageable pageable);

    Page<Alerta> findByTipoOrderByFechaGeneracionDesc(TipoAlerta tipo, Pageable pageable);

    long countByEstado(EstadoAlerta estado);

    List<Alerta> findByEstadoAndFechaGeneracionBefore(EstadoAlerta estado, LocalDateTime limite);
}
