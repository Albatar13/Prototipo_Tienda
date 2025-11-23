package com.textil.sistema.dto;

import lombok.Data;
import java.util.Date;

@Data
public class ReporteDTO {
    private Integer id;
    private Date fechaGeneracion;
    private String tipo;
    private String rutaArchivo;
    private Integer produccionId;
    private String nombreEmpresa;
}
