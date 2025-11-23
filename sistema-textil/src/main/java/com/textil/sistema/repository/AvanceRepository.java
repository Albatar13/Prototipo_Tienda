package com.textil.sistema.repository;

import com.textil.sistema.model.Avance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.Date;
import java.util.List;

@Repository
public interface AvanceRepository extends JpaRepository<Avance, Integer> {
    List<Avance> findByOperarioCedula(Integer cedula);
    List<Avance> findByProduccionId(Integer produccionId);
    List<Avance> findByLoteId(Integer loteId);
    
    @Query("SELECT a FROM Avance a WHERE a.fecha BETWEEN :fechaInicio AND :fechaFin")
    List<Avance> findByFechaBetween(Date fechaInicio, Date fechaFin);
    
    @Query("SELECT a FROM Avance a WHERE a.operario.cedula = :cedula AND a.fecha BETWEEN :fechaInicio AND :fechaFin")
    List<Avance> findByOperarioAndFecha(Integer cedula, Date fechaInicio, Date fechaFin);
    
    @Query("SELECT SUM(a.cantidad) FROM Avance a WHERE a.operario.cedula = :cedula")
    Integer sumCantidadByOperario(Integer cedula);
}