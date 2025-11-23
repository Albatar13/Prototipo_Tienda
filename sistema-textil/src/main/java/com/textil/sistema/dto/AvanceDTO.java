package com.textil.sistema.dto;

import lombok.Data;
import java.util.Date;

@Data
public class AvanceDTO {
    private Integer id;
    private Date fecha;
    private Integer cantidad;
    private Integer operarioCedula;
    private String nombreOperario;
    private Integer produccionId;
    private Integer loteId;
}
