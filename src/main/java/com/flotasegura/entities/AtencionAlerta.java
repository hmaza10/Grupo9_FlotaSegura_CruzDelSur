package com.flotasegura.entities;

import com.flotasegura.entities.enums.ResultadoAtencion;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "tbl_atencion_alerta")
public class AtencionAlerta {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_atencion")
    private Long idAtencion;

    @OneToOne
    @JoinColumn(name = "id_alerta", nullable = false, unique = true)
    private Alerta alerta;

    @ManyToOne
    @JoinColumn(name = "id_operador", nullable = false)
    private Usuario operador;

    @Enumerated(EnumType.STRING)
    @Column(name = "resultado", nullable = false, length = 20)
    private ResultadoAtencion resultado;

    @Column(name = "comentario", nullable = false, length = 500)
    private String comentario;

    @Column(name = "conductor_contactado")
    private Boolean conductorContactado = false;

    @Column(name = "fecha_atencion", updatable = false)
    private LocalDateTime fechaAtencion;

    @ManyToOne
    @JoinColumn(name = "id_supervisor")
    private Usuario supervisorEscalado;

    @Column(name = "fecha_escalamiento")
    private LocalDateTime fechaEscalamiento;

    @Column(name = "fecha_respuesta")
    private LocalDateTime fechaRespuesta;

    @Column(name = "comentario_supervisor", length = 500)
    private String comentarioSupervisor;

    @Column(name = "fecha_resolucion")
    private LocalDateTime fechaResolucion;

    @PrePersist
    private void registrarAtencion() {
        fechaAtencion = LocalDateTime.now();
    }
}
