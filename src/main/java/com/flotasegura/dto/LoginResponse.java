package com.flotasegura.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {
    private Integer idUsuario;
    private String nombres;
    private String apellidos;
    private String email;
    private String rol;
}
