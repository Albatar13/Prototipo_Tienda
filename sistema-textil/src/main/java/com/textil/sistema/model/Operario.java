package com.textil.sistema.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.util.ArrayList;
import java.util.List;

/**
 * Clase que representa un operario del sistema textil
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "operarios")
@PrimaryKeyJoinColumn(name = "cedula")
public class Operario extends Persona {
    
    @Column(name = "cargo", length = 50)
    private String cargo;
    
    @Column(name = "id_operario")
    private Integer id;
    
    @Column(name = "nombre_modulo", length = 100)
    private String nombreModulo;
    
    @OneToMany(mappedBy = "operario", cascade = CascadeType.ALL)
    private List<Avance> avances = new ArrayList<>();
    
    /**
     * Consulta el avance del operario
     */
    public void consultarAvance() {
        // Implementación del servicio
    }
}