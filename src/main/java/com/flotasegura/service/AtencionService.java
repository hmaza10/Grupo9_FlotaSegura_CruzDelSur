package com.flotasegura.service;

import com.flotasegura.dto.AtencionRequest;
import com.flotasegura.dto.EscalarRequest;
import com.flotasegura.entities.Alerta;
import com.flotasegura.entities.AtencionAlerta;
import com.flotasegura.entities.Usuario;
import com.flotasegura.entities.enums.EstadoAlerta;
import com.flotasegura.entities.enums.ResultadoAtencion;
import com.flotasegura.exception.ApiException;
import com.flotasegura.repository.AlertaRepository;
import com.flotasegura.repository.AtencionAlertaRepository;
import com.flotasegura.repository.UsuarioRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class AtencionService {

    private static final ZoneId LIMA = ZoneId.of("America/Lima");

    private final AtencionAlertaRepository atencionRepository;
    private final AlertaRepository alertaRepository;
    private final UsuarioRepository usuarioRepository;
    private final int minutosEscalamiento;

    public AtencionService(AtencionAlertaRepository atencionRepository, AlertaRepository alertaRepository,
                           UsuarioRepository usuarioRepository,
                           @Value("${flotasegura.alerta.minutos-escalamiento}") int minutosEscalamiento) {
        this.atencionRepository = atencionRepository;
        this.alertaRepository = alertaRepository;
        this.usuarioRepository = usuarioRepository;
        this.minutosEscalamiento = minutosEscalamiento;
    }

    public Page<AtencionAlerta> listarPaginado(int page, int size, String resultado) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.max(1, Math.min(size, 50)),
                Sort.by("fechaAtencion").descending());
        if (resultado != null && !resultado.isBlank()) {
            return atencionRepository.findByResultadoOrderByFechaAtencionDesc(parsearResultado(resultado), pageable);
        }
        return atencionRepository.findAll(pageable);
    }

    public AtencionAlerta obtenerPorAlerta(Long idAlerta) {
        return atencionRepository.findByAlerta_IdAlerta(idAlerta)
                .orElseThrow(() -> ApiException.noEncontrado("La alerta aun no tiene una atencion registrada"));
    }

    public List<Usuario> listarSupervisores() {
        return usuarioRepository.findByRol_NombreAndActivoTrue("SUPERVISOR");
    }

    @Transactional
    public AtencionAlerta registrar(AtencionRequest datos, String emailOperador) {
        validar(datos);

        Alerta alerta = alertaRepository.findById(datos.getIdAlerta())
                .orElseThrow(() -> ApiException.noEncontrado("La alerta no existe"));
        if (alerta.getEstado() != EstadoAlerta.PENDIENTE
                || atencionRepository.existsByAlerta_IdAlerta(alerta.getIdAlerta())) {
            throw ApiException.conflicto("La alerta ya fue atendida");
        }
        Usuario operador = usuarioRepository.findByEmail(emailOperador)
                .orElseThrow(() -> ApiException.noEncontrado("El operador no existe"));

        AtencionAlerta atencion = new AtencionAlerta();
        atencion.setAlerta(alerta);
        atencion.setOperador(operador);
        atencion.setResultado(datos.getResultado());
        atencion.setComentario(datos.getComentario().trim());
        atencion.setConductorContactado(false);

        alerta.setEstado(datos.getResultado() == ResultadoAtencion.ALERTA_REAL
                ? EstadoAlerta.EN_ESPERA
                : EstadoAlerta.ATENDIDA);
        alertaRepository.save(alerta);
        return atencionRepository.save(atencion);
    }

    @Transactional
    public AtencionAlerta confirmarRespuesta(Long idAlerta) {
        Alerta alerta = alertaRepository.findById(idAlerta)
                .orElseThrow(() -> ApiException.noEncontrado("La alerta no existe"));
        AtencionAlerta atencion = atencionRepository.findByAlerta_IdAlerta(idAlerta)
                .orElseThrow(() -> ApiException.conflicto("La alerta aun no fue atendida por el centro de control"));

        if (alerta.getEstado() != EstadoAlerta.EN_ESPERA) {
            throw ApiException.conflicto("La alerta no esta esperando la respuesta del conductor");
        }

        atencion.setConductorContactado(true);
        atencion.setFechaRespuesta(LocalDateTime.now(LIMA));
        alerta.setEstado(EstadoAlerta.ATENDIDA);
        alertaRepository.save(alerta);
        return atencionRepository.save(atencion);
    }

    @Transactional
    public AtencionAlerta escalar(Long idAlerta, EscalarRequest datos) {
        if (datos.getIdSupervisor() == null) {
            throw invalido("idSupervisor", "El supervisor es obligatorio");
        }
        Alerta alerta = alertaRepository.findById(idAlerta)
                .orElseThrow(() -> ApiException.noEncontrado("La alerta no existe"));
        AtencionAlerta atencion = atencionRepository.findByAlerta_IdAlerta(idAlerta)
                .orElseThrow(() -> ApiException.conflicto("La alerta aun no fue atendida por el centro de control"));

        if (alerta.getEstado() == EstadoAlerta.ESCALADA) {
            throw ApiException.conflicto("La alerta ya fue escalada");
        }
        if (alerta.getEstado() != EstadoAlerta.EN_ESPERA) {
            throw ApiException.conflicto("Solo se escalan las alertas que esperan la respuesta del conductor");
        }
        if (LocalDateTime.now(LIMA).isBefore(atencion.getFechaAtencion().plusMinutes(minutosEscalamiento))) {
            throw ApiException.conflicto("Aun no pasan " + minutosEscalamiento
                    + " minutos desde la atencion. Espere la respuesta del conductor");
        }

        Usuario supervisor = usuarioRepository.findById(datos.getIdSupervisor()).orElse(null);
        if (supervisor == null || !Boolean.TRUE.equals(supervisor.getActivo())
                || !"SUPERVISOR".equals(supervisor.getRol().getNombre())) {
            throw invalido("idSupervisor", "El supervisor no existe o esta inactivo");
        }

        atencion.setSupervisorEscalado(supervisor);
        atencion.setFechaEscalamiento(LocalDateTime.now(LIMA));
        alerta.setEstado(EstadoAlerta.ESCALADA);
        alertaRepository.save(alerta);
        return atencionRepository.save(atencion);
    }

    private void validar(AtencionRequest d) {
        if (d.getIdAlerta() == null) {
            throw invalido("idAlerta", "La alerta es obligatoria");
        }
        if (d.getResultado() == null) {
            throw invalido("resultado", "El resultado es obligatorio");
        }
        if (d.getComentario() == null || d.getComentario().isBlank()) {
            throw invalido("comentario", "El comentario es obligatorio");
        }
        if (d.getComentario().trim().length() > 500) {
            throw invalido("comentario", "El comentario no puede superar los 500 caracteres");
        }
    }

    private ResultadoAtencion parsearResultado(String texto) {
        try {
            return ResultadoAtencion.valueOf(texto.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw invalido("resultado", "Resultado inválido. Use ALERTA_REAL o FALSA_ALARMA");
        }
    }

    private ApiException invalido(String campo, String mensaje) {
        return ApiException.validacion(Map.of(campo, mensaje));
    }
}