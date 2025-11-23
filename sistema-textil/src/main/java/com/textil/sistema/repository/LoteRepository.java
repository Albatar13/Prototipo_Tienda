package com.textil.sistema.repository;

import com.textil.sistema.model.Lote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.Date;
import java.util.List;

@Repository
public interface LoteRepository extends JpaRepository<Lote, Integer> {
    List<Lote> findByProduccionId(Integer produccionId);
    List<Lote> findByEstado(String estado);
    
    @Query("SELECT l FROM Lote l WHERE l.fecha BETWEEN :fechaInicio AND :fechaFin")
    List<Lote> findByFechaBetween(Date fechaInicio, Date fechaFin);
}