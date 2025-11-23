package com.textil.sistema.repository;

import com.textil.sistema.model.Operario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public interface OperarioRepository extends JpaRepository<Operario, Integer> {
    Optional<Operario> findByCedula(Integer cedula);
    List<Operario> findByEstado(Boolean estado);
}