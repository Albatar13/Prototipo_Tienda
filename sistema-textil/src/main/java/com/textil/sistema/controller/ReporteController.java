package com.textil.sistema.controller;

import com.textil.sistema.dto.FiltroReporteDTO;
import com.textil.sistema.dto.ReporteDTO;
import com.textil.sistema.model.Reporte;
import com.textil.sistema.service.ReporteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/reportes")
@CrossOrigin(origins = "*")
public class ReporteController {
    
    @Autowired
    private ReporteService reporteService;
    
    @PostMapping("/lote/{loteId}")
    public ResponseEntity<Reporte> generarReporteLote(
            @PathVariable Integer loteId,
            @RequestParam String tipo,
            @RequestParam Integer adminCedula) {
        try {
            Reporte reporte = reporteService.generarReportePorLote(loteId, tipo, adminCedula);
            return ResponseEntity.ok(reporte);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @PostMapping("/filtros")
    public ResponseEntity<Reporte> generarReporteConFiltros(
            @RequestBody FiltroReporteDTO filtro,
            @RequestParam String tipo,
            @RequestParam Integer adminCedula) {
        try {
            Reporte reporte = reporteService.generarReporteConFiltros(filtro, tipo, adminCedula);
            return ResponseEntity.ok(reporte);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping
    public ResponseEntity<List<ReporteDTO>> listarReportes() {
        return ResponseEntity.ok(reporteService.listarReportes());
    }
}



