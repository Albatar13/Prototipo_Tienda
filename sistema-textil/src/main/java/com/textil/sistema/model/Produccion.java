package com.textil.sistema.model;

import jakarta.persistence.*;
import lombok.Data;
import java.util.ArrayList;
import java.util.List;

/**
 * Clase que representa una producción en el sistema
 */
@Data
@Entity
@Table(name = "producciones")
public class Produccion {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;
    
    @Column(name = "nombre_empresa", nullable = false, length = 100)
    private String nombreEmpresa;
    
    @Column(name = "meta", nullable = false)
    private Integer meta;
    
    @Column(name = "avance_actual", nullable = false)
    private Integer avanceActual = 0;
    
    @Column(name = "estado", nullable = false)
    private Boolean estado = true;
    
    @OneToMany(mappedBy = "produccion", cascade = CascadeType.ALL)
    private List<Avance> avances = new ArrayList<>();
    
    @OneToMany(mappedBy = "produccion", cascade = CascadeType.ALL)
    private List<Lote> lotes = new ArrayList<>();
    
    @ManyToOne
    @JoinColumn(name = "administrador_cedula")
    private Administrador administrador;
    
    /**
     * Consulta el avance actual de la producción
     */
    public void consultarAvance() {
        // Implementación del servicio
    }
    
    /**
     * Actualiza el avance de la producción
     * @param cantidad Cantidad de prendas a agregar
     */
    public void actualizarAvance(int cantidad) {
        this.avanceActual += cantidad;
    }
    
    /**
     * Calcula el porcentaje de avance
     * @return Porcentaje de avance (0-100)
     */
    public double calcularPorcentajeAvance() {
        if (meta == null || meta == 0) {
            return 0.0;
        }
        return (avanceActual * 100.0) / meta;
    }
}