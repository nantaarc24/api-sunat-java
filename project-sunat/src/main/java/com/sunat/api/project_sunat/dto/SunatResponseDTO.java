package com.sunat.api.project_sunat.dto;

import lombok.Data;

/**
 * Objeto de transferencia de datos para la respuesta de la API externa.
 * Aplica Clean Code: Separa el modelo interno del modelo de transporte.
 */
@Data
public class SunatResponseDTO {
    private String ruc;
    private String razonSocial;
    private String estado;
    private String condicion;
    private String direccion;
    private String ubigeo;
}
