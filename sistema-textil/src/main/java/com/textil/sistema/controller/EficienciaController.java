package com.textil.sistema.controller;

import com.textil.sistema.dto.EficienciaEmpleadoDTO;
import com.textil.sistema.dto.FiltroRendimientoDTO;
import com.textil.sistema.service.EficienciaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/eficiencia")
@CrossOrigin(origins = "*")
public class EficienciaController {
    
    @Autowired
    private EficienciaService eficienciaService;
    
    @GetMapping("/tabla")
    public ResponseEntity<List<EficienciaEmpleadoDTO>> generarTablaEficiencia() {
        return ResponseEntity.ok(eficienciaService.generarTablaEficiencia());
    }
    
    @GetMapping("/operario/{cedula}")
    public ResponseEntity<EficienciaEmpleadoDTO> consultarEficienciaPersonal(@PathVariable Integer cedula) {
        try {
            return ResponseEntity.ok(eficienciaService.consultarEficienciaPersonal(cedula));
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @PostMapping("/filtros")
    public ResponseEntity<List<EficienciaEmpleadoDTO>> aplicarFiltros(@RequestBody FiltroRendimientoDTO filtro) {
        return ResponseEntity.ok(eficienciaService.aplicarFiltrosRendimiento(filtro));
    }
}
