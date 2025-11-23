package com.textil.sistema.service;

import com.textil.sistema.dto.EficienciaEmpleadoDTO;
import com.textil.sistema.dto.FiltroRendimientoDTO;
import com.textil.sistema.model.Avance;
import com.textil.sistema.model.Operario;
import com.textil.sistema.repository.AvanceRepository;
import com.textil.sistema.repository.OperarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Servicio para cálculo de eficiencia (RF-05, RF-06)
 */
@Service
public class EficienciaService {
    
    @Autowired
    private AvanceRepository avanceRepository;
    
    @Autowired
    private OperarioRepository operarioRepository;
    
    /**
     * RF-05: Genera tabla de eficiencia por empleado
     * @return Lista de eficiencia de empleados
     */
    public List<EficienciaEmpleadoDTO> generarTablaEficiencia() {
        List<Operario> operarios = operarioRepository.findByEstado(true);
        
        return operarios.stream()
            .map(this::calcularEficienciaOperario)
            .sorted((e1, e2) -> e2.getTotalPrendas().compareTo(e1.getTotalPrendas()))
            .collect(Collectors.toList());
    }
    
    /**
     * RF-05: Consulta la eficiencia personal de un empleado
     * @param cedula Cédula del empleado
     * @return Eficiencia del empleado
     */
    public EficienciaEmpleadoDTO consultarEficienciaPersonal(Integer cedula) {
        Operario operario = operarioRepository.findByCedula(cedula)
            .orElseThrow(() -> new RuntimeException("Operario no encontrado"));
        
        return calcularEficienciaOperario(operario);
    }
    
    /**
     * RF-06: Aplica filtros de rendimiento
     * @param filtro Parámetros de filtro
     * @return Lista filtrada de eficiencia
     */
    public List<EficienciaEmpleadoDTO> aplicarFiltrosRendimiento(FiltroRendimientoDTO filtro) {
        List<Avance> avances = obtenerAvancesFiltrados(filtro);
        
        // Agrupar por operario
        Map<Integer, List<Avance>> avancesPorOperario = avances.stream()
            .collect(Collectors.groupingBy(a -> a.getOperario().getCedula()));
        
        return avancesPorOperario.entrySet().stream()
            .map(entry -> {
                Integer cedula = entry.getKey();
                List<Avance> avancesOperario = entry.getValue();
                Operario operario = avancesOperario.get(0).getOperario();
                
                return calcularEficienciaConAvances(operario, avancesOperario);
            })
            .sorted((e1, e2) -> e2.getTotalPrendas().compareTo(e1.getTotalPrendas()))
            .collect(Collectors.toList());
    }
    
    /**
     * Obtiene avances según filtros aplicados
     */
    private List<Avance> obtenerAvancesFiltrados(FiltroRendimientoDTO filtro) {
        List<Avance> avances = avanceRepository.findAll();
        
        // Filtrar por empleado
        if (filtro.getOperarioCedula() != null) {
            avances = avances.stream()
                .filter(a -> a.getOperario().getCedula().equals(filtro.getOperarioCedula()))
                .collect(Collectors.toList());
        }
        
        // Filtrar por fecha
        if (filtro.getFechaInicio() != null && filtro.getFechaFin() != null) {
            avances = avances.stream()
                .filter(a -> !a.getFecha().before(filtro.getFechaInicio()) 
                          && !a.getFecha().after(filtro.getFechaFin()))
                .collect(Collectors.toList());
        }
        
        // Filtrar por lote
        if (filtro.getLoteId() != null) {
            avances = avances.stream()
                .filter(a -> a.getLote() != null && a.getLote().getId().equals(filtro.getLoteId()))
                .collect(Collectors.toList());
        }
        
        return avances;
    }
    
    /**
     * Calcula la eficiencia de un operario
     */
    private EficienciaEmpleadoDTO calcularEficienciaOperario(Operario operario) {
        List<Avance> avances = avanceRepository.findByOperarioCedula(operario.getCedula());
        return calcularEficienciaConAvances(operario, avances);
    }
    
    /**
     * Calcula eficiencia con lista de avances específica
     */
    private EficienciaEmpleadoDTO calcularEficienciaConAvances(Operario operario, List<Avance> avances) {
        EficienciaEmpleadoDTO dto = new EficienciaEmpleadoDTO();
        dto.setCedula(operario.getCedula());
        dto.setNombre(operario.getNombre());
        dto.setCargo(operario.getCargo());
        dto.setNombreModulo(operario.getNombreModulo());
        
        Integer totalPrendas = avances.stream()
            .mapToInt(Avance::getCantidad)
            .sum();
        dto.setTotalPrendas(totalPrendas);
        
        // Calcular días trabajados
        Set<Date> diasTrabajados = avances.stream()
            .map(a -> truncarFecha(a.getFecha()))
            .collect(Collectors.toSet());
        dto.setDiasTrabajados(diasTrabajados.size());
        
        // Calcular promedio diario
        if (diasTrabajados.size() > 0) {
            dto.setPromedioDiario((double) totalPrendas / diasTrabajados.size());
        } else {
            dto.setPromedioDiario(0.0);
        }
        
        // Calcular eficiencia (asumiendo 100 prendas/día como objetivo)
        double eficiencia = diasTrabajados.size() > 0 
            ? (dto.getPromedioDiario() / 100.0) * 100 
            : 0.0;
        dto.setEficiencia(Math.min(eficiencia, 200.0)); // Máximo 200%
        
        dto.setTotalRegistros(avances.size());
        
        return dto;
    }
    
    /**
     * Trunca la fecha a solo día (sin hora)
     */
    private Date truncarFecha(Date fecha) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(fecha);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTime();
    }
}