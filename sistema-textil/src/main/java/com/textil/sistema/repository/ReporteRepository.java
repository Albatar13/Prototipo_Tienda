package com.textil.sistema.repository;

import com.textil.sistema.model.Reporte;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Date;
import java.util.List;

@Repository
public interface ReporteRepository extends JpaRepository<Reporte, Integer> {
    List<Reporte> findByProduccionId(Integer produccionId);
    List<Reporte> findByTipo(String tipo);
    List<Reporte> findByFechaGeneracionBetween(Date inicio, Date fin);
}