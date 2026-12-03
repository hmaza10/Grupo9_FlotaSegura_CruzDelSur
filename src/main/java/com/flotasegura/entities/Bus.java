package com.flotasegura.entities;

import com.flotasegura.entities.enums.EstadoBus;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
@Entity
@Table(name = "tbl_bus")
public class Bus {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_bus")
    private Integer idBus;

    @Column(name = "placa", nullable = false, unique = true, length = 7)
    private String placa;

    @Column(name = "marca", nullable = false, length = 40)
    private String marca;

    @Column(name = "modelo", nullable = false, length = 40)
    private String modelo;

    @Column(name = "numero_asientos", nullable = false)
    private Integer numeroAsientos;

    @Column(name = "estado", nullable = false, length = 20)
    private EstadoBus estado = EstadoBus.ACTIVO;

    @ManyToOne
    @JoinColumn(name = "id_conductor")
    private Conductor conductor;

    @PrePersist
    @PreUpdate
    private void normalizarPlaca() {
        if (placa != null) {
            placa = placa.trim().toUpperCase();
        }
    }
}
