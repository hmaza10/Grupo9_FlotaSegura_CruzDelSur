package com.flotasegura.repository;

import com.flotasegura.entities.Bus;
import com.flotasegura.entities.enums.EstadoBus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BusRepository extends JpaRepository<Bus, Integer> {
    Optional<Bus> findByPlaca(String placa);

    boolean existsByPlaca(String placa);

    boolean existsByPlacaAndIdBusNot(String placa, Integer idBus);

    List<Bus> findByEstado(EstadoBus estado);

    Page<Bus> findByEstado(EstadoBus estado, Pageable pageable);

    Page<Bus> findByPlacaContainingIgnoreCase(String placa, Pageable pageable);

    Page<Bus> findByMarcaContainingIgnoreCase(String marca, Pageable pageable);

    List<Bus> findByConductor_IdConductor(Integer idConductor);
}
