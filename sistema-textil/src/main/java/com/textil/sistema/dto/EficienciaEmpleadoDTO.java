package com.textil.sistema.dto;

import lombok.Data;

@Data
public class EficienciaEmpleadoDTO {
    private Integer cedula;
    private String nombre;
    private String cargo;
    private String nombreModulo;
    private Integer totalPrendas;
    private Integer diasTrabajados;
    private Double promedioDiario;
    private Double eficiencia;
    private Integer totalRegistros;
}
