package com.textil.sistema.dto;

import lombok.Data;
import java.util.Date;

@Data
public class FiltroRendimientoDTO {
    private Integer operarioCedula;
    private Date fechaInicio;
    private Date fechaFin;
    private Integer loteId;
}
