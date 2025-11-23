package com.textil.sistema.controller;

import com.textil.sistema.dto.LoteDTO;
import com.textil.sistema.model.Lote;
import com.textil.sistema.service.LoteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/lotes")
@CrossOrigin(origins = "*")
public class LoteController {
    
    @Autowired
    private LoteService loteService;
    
    @PostMapping
    public ResponseEntity<Lote> registrarLote(@RequestBody LoteDTO loteDTO) {
        try {
            Lote lote = loteService.registrarNuevoLote(loteDTO);
            return ResponseEntity.ok(lote);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/produccion/{produccionId}")
    public ResponseEntity<List<LoteDTO>> obtenerLotesPorProduccion(@PathVariable Integer produccionId) {
        return ResponseEntity.ok(loteService.obtenerLotesPorProduccion(produccionId));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Lote> obtenerLote(@PathVariable Integer id) {
        try {
            return ResponseEntity.ok(loteService.obtenerLotePorId(id));
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @GetMapping("/estado/{estado}")
    public ResponseEntity<List<LoteDTO>> obtenerLotesPorEstado(@PathVariable String estado) {
        return ResponseEntity.ok(loteService.obtenerLotesPorEstado(estado));
    }
    
    @GetMapping("/fecha")
    public ResponseEntity<List<LoteDTO>> obtenerLotesPorFecha(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date fechaInicio,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date fechaFin) {
        return ResponseEntity.ok(loteService.obtenerLotesPorFecha(fechaInicio, fechaFin));
    }
    
    @PutMapping("/{id}/actualizar-cantidad")
    public ResponseEntity<Lote> actualizarCantidad(
            @PathVariable Integer id,
            @RequestParam Integer cantidad) {
        try {
            return ResponseEntity.ok(loteService.actualizarCantidadTerminada(id, cantidad));
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}

// =====================================

