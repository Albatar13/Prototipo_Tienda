package com.textil.sistema.model;

import jakarta.persistence.*;
import lombok.Data;

/**
 * Clase base para las personas del sistema
 */
@Data
@Entity
@Table(name = "personas")
@Inheritance(strategy = InheritanceType.JOINED)
public class Persona {
    
    @Id
    @Column(name = "cedula")
    private Integer cedula;
    
    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;
    
    @Column(name = "estado", nullable = false)
    private Boolean estado = true;
    
    /**
     * Agrega una nueva persona al sistema
     */
    public void agregarPersona() {
        this.estado = true;
    }
}