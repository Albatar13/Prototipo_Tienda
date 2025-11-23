package com.textil.sistema.dto;

import lombok.Data;

@Data
public class AvanceProduccionDTO {
    private Integer produccionId;
    private Integer loteId;
    private String nombreEmpresa;
    private Integer meta;
    private Integer cantidadTerminada;
    private Double porcentajeAvance;
    private Boolean estado;
    private Integer totalRegistros;
}
