package com.flotasegura.repository;

import com.flotasegura.entities.Lectura;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface LecturaRepository extends JpaRepository<Lectura, Long> {
    boolean existsByBus_IdBusAndFechaHora(Integer idBus, LocalDateTime fechaHora);

    // Última posición conocida de un bus
    Optional<Lectura> findFirstByBus_IdBusOrderByFechaHoraDesc(Integer idBus);

    Page<Lectura> findByBus_IdBusOrderByFechaHoraDesc(Integer idBus, Pageable pageable);

    List<Lectura> findByBus_IdBusAndFechaHoraBetweenOrderByFechaHoraAsc(Integer idBus, LocalDateTime desde, LocalDateTime hasta);

    // Última lectura de cada bus (vista general de la flota)
    @Query("SELECT l FROM Lectura l WHERE l.fechaHora = " +
            "(SELECT MAX(l2.fechaHora) FROM Lectura l2 WHERE l2.bus = l.bus)")
    List<Lectura> ultimasLecturasPorBus();
}
