package com.textil.sistema.model;

import jakarta.persistence.*;
import lombok.Data;
import java.util.Date;

/**
 * Clase que representa un reporte del sistema
 */
@Data
@Entity
@Table(name = "reportes")
public class Reporte {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;
    
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "fecha_generacion", nullable = false)
    private Date fechaGeneracion;
    
    @Column(name = "tipo", nullable = false, length = 20)
    private String tipo;
    
    @ManyToOne
    @JoinColumn(name = "produccion_id", nullable = false)
    private Produccion produccion;
    
    @ManyToOne
    @JoinColumn(name = "administrador_cedula")
    private Administrador administrador;
    
    @Column(name = "ruta_archivo", length = 255)
    private String rutaArchivo;
    
    /**
     * Genera el reporte
     */
    public void generar() {
        this.fechaGeneracion = new Date();
    }
    
    /**
     * Exporta el reporte a formato PDF
     */
    public void exportarPDF() {
        this.tipo = "PDF";
    }
    
    /**
     * Exporta el reporte a formato Excel
     */
    public void exportarExcel() {
        this.tipo = "EXCEL";
    }
}