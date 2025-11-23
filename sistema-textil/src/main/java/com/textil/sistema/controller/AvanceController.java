package com.textil.sistema.controller;

import com.textil.sistema.dto.AvanceDTO;
import com.textil.sistema.dto.AvanceProduccionDTO;
import com.textil.sistema.model.Avance;
import com.textil.sistema.service.AvanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/avances")
@CrossOrigin(origins = "*")
public class AvanceController {
    
    @Autowired
    private AvanceService avanceService;
    
    @PostMapping
    public ResponseEntity<Avance> registrarAvance(@RequestBody AvanceDTO avanceDTO) {
        try {
            Avance avance = avanceService.registrarAvance(avanceDTO);
            return ResponseEntity.ok(avance);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Avance> modificarAvance(
            @PathVariable Integer id,
            @RequestParam Integer cantidad) {
        try {
            return ResponseEntity.ok(avanceService.modificarAvance(id, cantidad));
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/produccion/{produccionId}")
    public ResponseEntity<AvanceProduccionDTO> consultarAvanceProduccion(@PathVariable Integer produccionId) {
        try {
            return ResponseEntity.ok(avanceService.consultarAvanceProduccion(produccionId));
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @GetMapping("/lote/{loteId}")
    public ResponseEntity<AvanceProduccionDTO> consultarAvanceLote(@PathVariable Integer loteId) {
        try {
            return ResponseEntity.ok(avanceService.consultarAvanceLote(loteId));
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @GetMapping("/operario/{cedula}")
    public ResponseEntity<List<AvanceDTO>> obtenerAvancesPorOperario(@PathVariable Integer cedula) {
        return ResponseEntity.ok(avanceService.obtenerAvancesPorOperario(cedula));
    }
    
    @GetMapping("/fecha")
    public ResponseEntity<List<AvanceDTO>> obtenerAvancesPorFecha(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date fechaInicio,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date fechaFin) {
        return ResponseEntity.ok(avanceService.obtenerAvancesPorFecha(fechaInicio, fechaFin));
    }
}
