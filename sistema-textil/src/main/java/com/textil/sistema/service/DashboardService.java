package com.textil.sistema.service;

import com.textil.sistema.dto.IndicadoresGeneralesDTO;
import com.textil.sistema.model.*;
import com.textil.sistema.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Servicio para el panel de indicadores (RF-08)
 */
@Service
public class DashboardService {
    
    @Autowired
    private ProduccionRepository produccionRepository;
    
    @Autowired
    private LoteRepository loteRepository;
    
    @Autowired
    private AvanceRepository avanceRepository;
    
    @Autowired
    private OperarioRepository operarioRepository;
    
    /**
     * RF-08: Genera el panel de indicadores generales
     * @return Indicadores del sistema
     */
    public IndicadoresGeneralesDTO obtenerIndicadoresGenerales() {
        IndicadoresGeneralesDTO indicadores = new IndicadoresGeneralesDTO();
        
        // Producciones activas
        List<Produccion> produccionesActivas = produccionRepository.findByEstado(true);
        indicadores.setTotalProduccionesActivas(produccionesActivas.size());
        
        // Calcular avance global
        int totalMeta = produccionesActivas.stream()
            .mapToInt(Produccion::getMeta)
            .sum();
        int totalAvance = produccionesActivas.stream()
            .mapToInt(Produccion::getAvanceActual)
            .sum();
        
        double porcentajeGlobal = totalMeta > 0 ? (totalAvance * 100.0) / totalMeta : 0.0;
        indicadores.setPorcentajeAvanceGlobal(porcentajeGlobal);
        indicadores.setTotalPrendasMeta(totalMeta);
        indicadores.setTotalPrendasTerminadas(totalAvance);
        
        // Lotes
        List<Lote> todosLotes = loteRepository.findAll();
        indicadores.setTotalLotes(todosLotes.size());
        indicadores.setLotesActivos((int) todosLotes.stream()
            .filter(l -> "ACTIVO".equals(l.getEstado()))
            .count());
        indicadores.setLotesCompletados((int) todosLotes.stream()
            .filter(l -> "COMPLETADO".equals(l.getEstado()))
            .count());
        
        // Operarios
        List<Operario> operariosActivos = operarioRepository.findByEstado(true);
        indicadores.setTotalOperariosActivos(operariosActivos.size());
        
        // Avances hoy
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        Date inicioHoy = cal.getTime();
        
        cal.add(Calendar.DAY_OF_MONTH, 1);
        Date finHoy = cal.getTime();
        
        List<Avance> avancesHoy = avanceRepository.findByFechaBetween(inicioHoy, finHoy);
        int prendasHoy = avancesHoy.stream()
            .mapToInt(Avance::getCantidad)
            .sum();
        indicadores.setPrendasProducidasHoy(prendasHoy);
        
        // Avances última semana
        cal.setTime(inicioHoy);
        cal.add(Calendar.DAY_OF_MONTH, -7);
        Date inicioSemana = cal.getTime();
        
        List<Avance> avancesSemana = avanceRepository.findByFechaBetween(inicioSemana, finHoy);
        int prendasSemana = avancesSemana.stream()
            .mapToInt(Avance::getCantidad)
            .sum();
        indicadores.setPrendasProducidasSemana(prendasSemana);
        
        // Promedio diario
        double promedioDiario = prendasSemana / 7.0;
        indicadores.setPromedioDiarioPrendas(promedioDiario);
        
        // Operario más productivo del día
        if (!avancesHoy.isEmpty()) {
            Map<Integer, Integer> produccionPorOperario = avancesHoy.stream()
                .collect(Collectors.groupingBy(
                    a -> a.getOperario().getCedula(),
                    Collectors.summingInt(Avance::getCantidad)
                ));
            
            Integer cedulaMasProductivo = Collections.max(produccionPorOperario.entrySet(), 
                Map.Entry.comparingByValue()).getKey();
            
            Operario masProductivo = operarioRepository.findByCedula(cedulaMasProductivo)
                .orElse(null);
            
            if (masProductivo != null) {
                indicadores.setOperarioMasProductivo(masProductivo.getNombre());
                indicadores.setPrendasOperarioMasProductivo(produccionPorOperario.get(cedulaMasProductivo));
            }
        }
        
        // Eficiencia global (comparado con objetivo de 100 prendas/operario/día)
        int operariosQueTrabajaron = (int) avancesHoy.stream()
            .map(a -> a.getOperario().getCedula())
            .distinct()
            .count();
        
        double eficienciaGlobal = operariosQueTrabajaron > 0 
            ? (prendasHoy / (operariosQueTrabajaron * 100.0)) * 100 
            : 0.0;
        indicadores.setEficienciaGlobal(Math.min(eficienciaGlobal, 200.0));
        
        // Fecha de actualización
        indicadores.setFechaActualizacion(new Date());
        
        return indicadores;
    }
    
    /**
     * RF-08: Actualiza los indicadores (llamado automáticamente)
     * @return Indicadores actualizados
     */
    public IndicadoresGeneralesDTO actualizarIndicadores() {
        // En tiempo real, simplemente recalcula
        return obtenerIndicadoresGenerales();
    }
    
    /**
     * Obtiene indicadores por producción específica
     * @param produccionId ID de la producción
     * @return Indicadores de la producción
     */
    public IndicadoresGeneralesDTO obtenerIndicadoresPorProduccion(Integer produccionId) {
        Produccion produccion = produccionRepository.findById(produccionId)
            .orElseThrow(() -> new RuntimeException("Producción no encontrada"));
        
        IndicadoresGeneralesDTO indicadores = new IndicadoresGeneralesDTO();
        
        indicadores.setTotalProduccionesActivas(1);
        indicadores.setTotalPrendasMeta(produccion.getMeta());
        indicadores.setTotalPrendasTerminadas(produccion.getAvanceActual());
        indicadores.setPorcentajeAvanceGlobal(produccion.calcularPorcentajeAvance());
        
        List<Lote> lotes = loteRepository.findByProduccionId(produccionId);
        indicadores.setTotalLotes(lotes.size());
        indicadores.setLotesActivos((int) lotes.stream()
            .filter(l -> "ACTIVO".equals(l.getEstado())).count());
        indicadores.setLotesCompletados((int) lotes.stream()
            .filter(l -> "COMPLETADO".equals(l.getEstado())).count());
        
        List<Avance> avances = avanceRepository.findByProduccionId(produccionId);
        int totalOperarios = (int) avances.stream()
            .map(a -> a.getOperario().getCedula())
            .distinct()
            .count();
        indicadores.setTotalOperariosActivos(totalOperarios);
        
        indicadores.setFechaActualizacion(new Date());
        
        return indicadores;
    }
}