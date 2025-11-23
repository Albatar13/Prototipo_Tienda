package com.textil.sistema.dto;

import lombok.Data;
import java.util.Date;

@Data
public class IndicadoresGeneralesDTO {
    // Producciones
    private Integer totalProduccionesActivas;
    private Integer totalPrendasMeta;
    private Integer totalPrendasTerminadas;
    private Double porcentajeAvanceGlobal;
    
    // Lotes
    private Integer totalLotes;
    private Integer lotesActivos;
    private Integer lotesCompletados;
    
    // Operarios
    private Integer totalOperariosActivos;
    private String operarioMasProductivo;
    private Integer prendasOperarioMasProductivo;
    
    // Producción
    private Integer prendasProducidasHoy;
    private Integer prendasProducidasSemana;
    private Double promedioDiarioPrendas;
    private Double eficienciaGlobal;
    
    // Metadata
    private Date fechaActualizacion;
}