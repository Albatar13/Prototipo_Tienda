package com.textil.sistema.dto;

import lombok.Data;
import java.util.Date;

@Data
public class FiltroReporteDTO {
    private Integer produccionId;
    private Integer loteId;
    private Integer operarioCedula;
    private Date fechaInicio;
    private Date fechaFin;
}
