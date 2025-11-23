package com.textil.sistema.dto;

import lombok.Data;
import java.util.Date;

@Data
public class LoteDTO {
    private Integer id;
    private Integer cantidad;
    private Date fecha;
    private String estado;
    private Integer cantidadTerminada;
    private Double porcentajeAvance;
    private Integer produccionId;
    private String nombreEmpresa;
}