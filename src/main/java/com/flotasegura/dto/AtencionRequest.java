package com.flotasegura.dto;

import com.flotasegura.entities.enums.ResultadoAtencion;
import lombok.Data;

@Data
public class AtencionRequest {
    private Long idAlerta;
    private ResultadoAtencion resultado;
    private String comentario;
    private Boolean conductorContactado = false;
}
