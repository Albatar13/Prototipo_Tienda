package com.textil.sistema.service;

import com.textil.sistema.dto.AvanceDTO;
import com.textil.sistema.dto.AvanceProduccionDTO;
import com.textil.sistema.model.*;
import com.textil.sistema.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Servicio para gestión de avances (RF-03, RF-04)
 */
@Service
public class AvanceService {
    
    @Autowired
    private AvanceRepository avanceRepository;
    
    @Autowired
    private OperarioRepository operarioRepository;
    
    @Autowired
    private ProduccionRepository produccionRepository;
    
    @Autowired
    private LoteRepository loteRepository;
    
    /**
     * RF-03: Registra la cantidad de prendas terminadas por empleado
     * @param avanceDTO Datos del avance
     * @return Avance registrado
     */
    @Transactional
    public Avance registrarAvance(AvanceDTO avanceDTO) {
        Operario operario = operarioRepository.findByCedula(avanceDTO.getOperarioCedula())
            .orElseThrow(() -> new RuntimeException("Operario no encontrado"));
        
        Produccion produccion = produccionRepository.findById(avanceDTO.getProduccionId())
            .orElseThrow(() -> new RuntimeException("Producción no encontrada"));
        
        Lote lote = null;
        if (avanceDTO.getLoteId() != null) {
            lote = loteRepository.findById(avanceDTO.getLoteId())
                .orElseThrow(() -> new RuntimeException("Lote no encontrado"));
        }
        
        Avance avance = new Avance();
        avance.registrarAvance(avanceDTO.getCantidad());
        avance.setOperario(operario);
        avance.setProduccion(produccion);
        avance.setLote(lote);
        
        Avance avanceGuardado = avanceRepository.save(avance);
        
        // RF-04: Actualizar avance automáticamente
        produccion.actualizarAvance(avanceDTO.getCantidad());
        produccionRepository.save(produccion);
        
        if (lote != null) {
            lote.actualizarCantidadTerminada(avanceDTO.getCantidad());
            loteRepository.save(lote);
        }
        
        return avanceGuardado;
    }
    
    /**
     * RF-03: Modifica un registro de producción
     * @param avanceId ID del avance
     * @param nuevaCantidad Nueva cantidad
     * @return Avance modificado
     */
    @Transactional
    public Avance modificarAvance(Integer avanceId, Integer nuevaCantidad) {
        Avance avance = avanceRepository.findById(avanceId)
            .orElseThrow(() -> new RuntimeException("Avance no encontrado"));
        
        Integer diferenciaAntigua = avance.getCantidad();
        Integer diferencia = nuevaCantidad - diferenciaAntigua;
        
        avance.setCantidad(nuevaCantidad);
        Avance avanceActualizado = avanceRepository.save(avance);
        
        // Actualizar producción
        Produccion produccion = avance.getProduccion();
        produccion.actualizarAvance(diferencia);
        produccionRepository.save(produccion);
        
        // Actualizar lote si existe
        if (avance.getLote() != null) {
            Lote lote = avance.getLote();
            lote.actualizarCantidadTerminada(diferencia);
            loteRepository.save(lote);
        }
        
        return avanceActualizado;
    }
    
    /**
     * RF-04: Consulta el avance de una producción
     * @param produccionId ID de la producción
     * @return Información del avance
     */
    public AvanceProduccionDTO consultarAvanceProduccion(Integer produccionId) {
        Produccion produccion = produccionRepository.findById(produccionId)
            .orElseThrow(() -> new RuntimeException("Producción no encontrada"));
        
        List<Avance> avances = avanceRepository.findByProduccionId(produccionId);
        
        AvanceProduccionDTO dto = new AvanceProduccionDTO();
        dto.setProduccionId(produccion.getId());
        dto.setNombreEmpresa(produccion.getNombreEmpresa());
        dto.setMeta(produccion.getMeta());
        dto.setCantidadTerminada(produccion.getAvanceActual());
        dto.setPorcentajeAvance(produccion.calcularPorcentajeAvance());
        dto.setEstado(produccion.getEstado());
        dto.setTotalRegistros(avances.size());
        
        return dto;
    }
    
    /**
     * RF-04: Consulta el avance de un lote específico
     * @param loteId ID del lote
     * @return Información del avance del lote
     */
    public AvanceProduccionDTO consultarAvanceLote(Integer loteId) {
        Lote lote = loteRepository.findById(loteId)
            .orElseThrow(() -> new RuntimeException("Lote no encontrado"));
        
        AvanceProduccionDTO dto = new AvanceProduccionDTO();
        dto.setLoteId(lote.getId());
        dto.setMeta(lote.getCantidad());
        dto.setCantidadTerminada(lote.getCantidadTerminada());
        dto.setPorcentajeAvance(lote.calcularPorcentajeAvance());
        dto.setEstado(lote.getEstado().equals("COMPLETADO"));
        
        return dto;
    }
    
    /**
     * Obtiene avances por operario
     * @param cedula Cédula del operario
     * @return Lista de avances
     */
    public List<AvanceDTO> obtenerAvancesPorOperario(Integer cedula) {
        return avanceRepository.findByOperarioCedula(cedula)
            .stream()
            .map(this::convertirADTO)
            .collect(Collectors.toList());
    }
    
    /**
     * Obtiene avances por fecha
     * @param fechaInicio Fecha inicio
     * @param fechaFin Fecha fin
     * @return Lista de avances
     */
    public List<AvanceDTO> obtenerAvancesPorFecha(Date fechaInicio, Date fechaFin) {
        return avanceRepository.findByFechaBetween(fechaInicio, fechaFin)
            .stream()
            .map(this::convertirADTO)
            .collect(Collectors.toList());
    }
    
    private AvanceDTO convertirADTO(Avance avance) {
        AvanceDTO dto = new AvanceDTO();
        dto.setId(avance.getId());
        dto.setFecha(avance.getFecha());
        dto.setCantidad(avance.getCantidad());
        dto.setOperarioCedula(avance.getOperario().getCedula());
        dto.setNombreOperario(avance.getOperario().getNombre());
        dto.setProduccionId(avance.getProduccion().getId());
        if (avance.getLote() != null) {
            dto.setLoteId(avance.getLote().getId());
        }
        return dto;
    }
}