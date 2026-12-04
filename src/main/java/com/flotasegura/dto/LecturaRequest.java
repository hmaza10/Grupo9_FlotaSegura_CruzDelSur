package com.flotasegura.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class LecturaRequest {
    private String placa;
    private Double latitud;
    private Double longitud;
    private Double velocidad;
    private Integer frenadasBruscas = 0;
    private LocalDateTime fechaHora;
}
