package com.textil.sistema.model;

import jakarta.persistence.*;
import lombok.Data;
import java.util.Date;

/**
 * Clase que representa un lote de confección
 */
@Data
@Entity
@Table(name = "lotes")
public class Lote {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;
    
    @Column(name = "cantidad", nullable = false)
    private Integer cantidad;
    
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "fecha", nullable = false)
    private Date fecha;
    
    @Column(name = "estado", length = 20)
    private String estado = "ACTIVO";
    
    @Column(name = "cantidad_terminada")
    private Integer cantidadTerminada = 0;
    
    @ManyToOne
    @JoinColumn(name = "produccion_id", nullable = false)
    private Produccion produccion;
    
    /**
     * Registra un nuevo lote
     * @param cantidad Cantidad de prendas del lote
     */
    public void registrarNuevoLote(int cantidad) {
        this.cantidad = cantidad;
        this.fecha = new Date();
        this.estado = "ACTIVO";
        this.cantidadTerminada = 0;
    }
    
    /**
     * Calcula el porcentaje de avance del lote
     * @return Porcentaje completado
     */
    public double calcularPorcentajeAvance() {
        if (cantidad == null || cantidad == 0) {
            return 0.0;
        }
        return (cantidadTerminada * 100.0) / cantidad;
    }
    
    /**
     * Actualiza la cantidad terminada del lote
     * @param cantidadNueva Cantidad a agregar
     */
    public void actualizarCantidadTerminada(int cantidadNueva) {
        this.cantidadTerminada += cantidadNueva;
        if (this.cantidadTerminada >= this.cantidad) {
            this.estado = "COMPLETADO";
        }
    }
}