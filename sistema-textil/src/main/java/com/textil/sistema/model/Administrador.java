package com.textil.sistema.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.util.ArrayList;
import java.util.List;

/**
 * Clase que representa un administrador del sistema
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "administradores")
@PrimaryKeyJoinColumn(name = "cedula")
public class Administrador extends Persona {
    
    @Column(name = "usuario", unique = true, nullable = false, length = 50)
    private String usuario;
    
    @Column(name = "clave", nullable = false)
    private String clave;
    
    @OneToMany(mappedBy = "administrador", cascade = CascadeType.ALL)
    private List<Reporte> reportes = new ArrayList<>();
    
    @OneToMany(mappedBy = "administrador", cascade = CascadeType.ALL)
    private List<Produccion> producciones = new ArrayList<>();
    
    /**
     * Consulta los avances globales de todas las producciones
     */
    public void consultarAvancesGlobales() {
        // Implementación del servicio
    }
    
    /**
     * Genera un nuevo reporte
     */
    public void generarReporte() {
        // Implementación del servicio
    }
    
    /**
     * Gestiona la producción del sistema
     */
    public void gestionarProduccion() {
        // Implementación del servicio
    }
}