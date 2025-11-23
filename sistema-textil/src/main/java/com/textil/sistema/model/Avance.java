package com.textil.sistema.model;

import jakarta.persistence.*;
import lombok.Data;
import java.util.Date;

/**
 * Clase que representa un avance de producción
 */
@Data
@Entity
@Table(name = "avances")
public class Avance {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;
    
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "fecha", nullable = false)
    private Date fecha;
    
    @Column(name = "cantidad", nullable = false)
    private Integer cantidad;
    
    @ManyToOne
    @JoinColumn(name = "produccion_id", nullable = false)
    private Produccion produccion;
    
    @ManyToOne
    @JoinColumn(name = "operario_cedula", nullable = false)
    private Operario operario;
    
    @ManyToOne
    @JoinColumn(name = "lote_id")
    private Lote lote;
    
    /**
     * Registra un nuevo avance de producción
     * @param cantidad Cantidad de prendas terminadas
     */
    public void registrarAvance(int cantidad) {
        this.cantidad = cantidad;
        this.fecha = new Date();
    }
}