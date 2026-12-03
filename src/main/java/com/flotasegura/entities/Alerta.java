package com.flotasegura.entities;

import com.flotasegura.entities.enums.EstadoAlerta;
import com.flotasegura.entities.enums.TipoAlerta;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "tbl_alerta")
public class Alerta {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_alerta")
    private Long idAlerta;

    @ManyToOne
    @JoinColumn(name = "id_bus", nullable = false)
    private Bus bus;

    @ManyToOne
    @JoinColumn(name = "id_conductor")
    private Conductor conductor;

    @ManyToOne
    @JoinColumn(name = "id_lectura", nullable = false)
    private Lectura lectura;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", nullable = false, length = 30)
    private TipoAlerta tipo;

    @Column(name = "valor_registrado")
    private Double valorRegistrado;

    @Column(name = "limite_aplicado")
    private Double limiteAplicado;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    private EstadoAlerta estado = EstadoAlerta.PENDIENTE;

    @Column(name = "fecha_generacion", updatable = false)
    private LocalDateTime fechaGeneracion;

    @PrePersist
    private void registrarGeneracion() {
        fechaGeneracion = LocalDateTime.now();
    }
}
