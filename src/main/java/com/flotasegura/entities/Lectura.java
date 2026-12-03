package com.flotasegura.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "tbl_lectura")
public class Lectura {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_lectura")
    private Long idLectura;

    @NotNull(message = "El bus es obligatorio")
    @ManyToOne
    @JoinColumn(name = "id_bus", nullable = false)
    private Bus bus;

    @Column(name = "latitud", nullable = false)
    private Double latitud;

    @Column(name = "longitud", nullable = false)
    private Double longitud;

    @Column(name = "velocidad", nullable = false)
    private Double velocidad; // km/h

    @Column(name = "frenadas_bruscas")
    private Integer frenadasBruscas = 0;

    @Column(name = "fecha_hora", nullable = false)
    private LocalDateTime fechaHora;

    @Column(name = "fecha_recepcion", updatable = false)
    private LocalDateTime fechaRecepcion;

    @PrePersist
    private void registrarRecepcion() {
        fechaRecepcion = LocalDateTime.now();
    }
}
