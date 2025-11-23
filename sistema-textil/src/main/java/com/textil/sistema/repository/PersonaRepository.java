package com.textil.sistema.repository;

import com.textil.sistema.model.Persona;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface PersonaRepository extends JpaRepository<Persona, Integer> {
    Optional<Persona> findByCedula(Integer cedula);
    boolean existsByCedula(Integer cedula);
}