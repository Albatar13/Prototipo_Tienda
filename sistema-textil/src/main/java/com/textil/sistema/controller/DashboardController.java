// DashboardController.java
package com.textil.sistema.controller;

import com.textil.sistema.dto.IndicadoresGeneralesDTO;
import com.textil.sistema.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
@CrossOrigin(origins = "*")
public class DashboardController {
    
    @Autowired
    private DashboardService dashboardService;
    
    @GetMapping("/indicadores")
    public ResponseEntity<IndicadoresGeneralesDTO> obtenerIndicadores() {
        return ResponseEntity.ok(dashboardService.obtenerIndicadoresGenerales());
    }
    
    @GetMapping("/indicadores/actualizar")
    public ResponseEntity<IndicadoresGeneralesDTO> actualizarIndicadores() {
        return ResponseEntity.ok(dashboardService.actualizarIndicadores());
    }
    
    @GetMapping("/indicadores/produccion/{produccionId}")
    public ResponseEntity<IndicadoresGeneralesDTO> obtenerIndicadoresProduccion(@PathVariable Integer produccionId) {
        try {
            return ResponseEntity.ok(dashboardService.obtenerIndicadoresPorProduccion(produccionId));
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
}