package com.textil.sistema.service;

import com.textil.sistema.dto.LoteDTO;
import com.textil.sistema.model.Lote;
import com.textil.sistema.model.Produccion;
import com.textil.sistema.repository.LoteRepository;
import com.textil.sistema.repository.ProduccionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Servicio para gestión de lotes (RF-02)
 */
@Service
public class LoteService {
    
    @Autowired
    private LoteRepository loteRepository;
    
    @Autowired
    private ProduccionRepository produccionRepository;
    
    /**
     * Registra un nuevo lote de confección
     * @param loteDTO Datos del lote
     * @return Lote creado
     */
    @Transactional
    public Lote registrarNuevoLote(LoteDTO loteDTO) {
        Produccion produccion = produccionRepository.findById(loteDTO.getProduccionId())
            .orElseThrow(() -> new RuntimeException("Producción no encontrada"));
        
        Lote lote = new Lote();
        lote.registrarNuevoLote(loteDTO.getCantidad());
        lote.setProduccion(produccion);
        
        return loteRepository.save(lote);
    }
    
    /**
     * Obtiene todos los lotes de una producción
     * @param produccionId ID de la producción
     * @return Lista de lotes
     */
    public List<LoteDTO> obtenerLotesPorProduccion(Integer produccionId) {
        return loteRepository.findByProduccionId(produccionId)
            .stream()
            .map(this::convertirADTO)
            .collect(Collectors.toList());
    }
    
    /**
     * Obtiene un lote por ID
     * @param id ID del lote
     * @return Lote encontrado
     */
    public Lote obtenerLotePorId(Integer id) {
        return loteRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Lote no encontrado"));
    }
    
    /**
     * Obtiene lotes por estado
     * @param estado Estado del lote
     * @return Lista de lotes
     */
    public List<LoteDTO> obtenerLotesPorEstado(String estado) {
        return loteRepository.findByEstado(estado)
            .stream()
            .map(this::convertirADTO)
            .collect(Collectors.toList());
    }
    
    /**
     * Obtiene lotes por rango de fechas
     * @param fechaInicio Fecha de inicio
     * @param fechaFin Fecha de fin
     * @return Lista de lotes
     */
    public List<LoteDTO> obtenerLotesPorFecha(Date fechaInicio, Date fechaFin) {
        return loteRepository.findByFechaBetween(fechaInicio, fechaFin)
            .stream()
            .map(this::convertirADTO)
            .collect(Collectors.toList());
    }
    
    /**
     * Actualiza la cantidad terminada de un lote
     * @param loteId ID del lote
     * @param cantidad Cantidad a agregar
     * @return Lote actualizado
     */
    @Transactional
    public Lote actualizarCantidadTerminada(Integer loteId, Integer cantidad) {
        Lote lote = obtenerLotePorId(loteId);
        lote.actualizarCantidadTerminada(cantidad);
        return loteRepository.save(lote);
    }
    
    /**
     * Convierte un Lote a DTO
     */
    private LoteDTO convertirADTO(Lote lote) {
        LoteDTO dto = new LoteDTO();
        dto.setId(lote.getId());
        dto.setCantidad(lote.getCantidad());
        dto.setFecha(lote.getFecha());
        dto.setEstado(lote.getEstado());
        dto.setCantidadTerminada(lote.getCantidadTerminada());
        dto.setPorcentajeAvance(lote.calcularPorcentajeAvance());
        dto.setProduccionId(lote.getProduccion().getId());
        dto.setNombreEmpresa(lote.getProduccion().getNombreEmpresa());
        return dto;
    }
}