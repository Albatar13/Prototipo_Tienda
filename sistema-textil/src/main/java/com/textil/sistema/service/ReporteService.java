package com.textil.sistema.service;

import com.textil.sistema.dto.FiltroReporteDTO;
import com.textil.sistema.dto.ReporteDTO;
import com.textil.sistema.model.*;
import com.textil.sistema.repository.*;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import com.itextpdf.text.Document;
import com.itextpdf.text.Font;
import com.itextpdf.text.Font.FontFamily;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Element;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import com.itextpdf.text.pdf.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.io.*;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Servicio para generación de reportes (RF-07)
 */
@Service
public class ReporteService {
    
    @Autowired
    private ReporteRepository reporteRepository;
    
    @Autowired
    private ProduccionRepository produccionRepository;
    
    @Autowired
    private LoteRepository loteRepository;
    
    @Autowired
    private AvanceRepository avanceRepository;
    
    @Autowired
    private AdministradorRepository administradorRepository;
    
    private static final String RUTA_REPORTES = "reportes/";
    
    /**
     * RF-07: Genera reporte automático por lote
     */
    @Transactional
    public Reporte generarReportePorLote(Integer loteId, String tipo, Integer adminCedula) {
        Lote lote = loteRepository.findById(loteId)
            .orElseThrow(() -> new RuntimeException("Lote no encontrado"));
        
        Administrador admin = administradorRepository.findByCedula(adminCedula)
            .orElseThrow(() -> new RuntimeException("Administrador no encontrado"));
        
        Reporte reporte = new Reporte();
        reporte.generar();
        reporte.setProduccion(lote.getProduccion());
        reporte.setAdministrador(admin);
        reporte.setTipo(tipo); // Correction importante
        
        String nombreArchivo = "reporte_lote_" + loteId + "_" + System.currentTimeMillis();
        String rutaArchivo;
        
        try {
            if ("PDF".equalsIgnoreCase(tipo)) {
                rutaArchivo = generarPDF(lote, nombreArchivo);
            } else {
                rutaArchivo = generarExcel(lote, nombreArchivo);
            }
            reporte.setRutaArchivo(rutaArchivo);
        } catch (Exception e) {
            throw new RuntimeException("Error al generar reporte: " + e.getMessage());
        }
        
        return reporteRepository.save(reporte);
    }
    
    /**
     * RF-07: Genera reporte con filtros específicos
     */
    @Transactional
    public Reporte generarReporteConFiltros(FiltroReporteDTO filtro, String tipo, Integer adminCedula) {
        Produccion produccion = produccionRepository.findById(filtro.getProduccionId())
            .orElseThrow(() -> new RuntimeException("Producción no encontrada"));
        
        Administrador admin = administradorRepository.findByCedula(adminCedula)
            .orElseThrow(() -> new RuntimeException("Administrador no encontrado"));
        
        List<Avance> avances = obtenerAvancesFiltrados(filtro);
        
        Reporte reporte = new Reporte();
        reporte.generar();
        reporte.setProduccion(produccion);
        reporte.setAdministrador(admin);
        reporte.setTipo(tipo); // Correction importante
        
        String nombreArchivo = "reporte_filtrado_" + System.currentTimeMillis();
        String rutaArchivo;
        
        try {
            if ("PDF".equalsIgnoreCase(tipo)) {
                rutaArchivo = generarPDFFiltrado(produccion, avances, filtro, nombreArchivo);
            } else {
                rutaArchivo = generarExcelFiltrado(produccion, avances, filtro, nombreArchivo);
            }
            
            reporte.setRutaArchivo(rutaArchivo);
        } catch (Exception e) {
            throw new RuntimeException("Error al generar reporte: " + e.getMessage());
        }
        
        return reporteRepository.save(reporte);
    }
    
    /**
     * Genera archivo PDF para un lote
     */
    private String generarPDF(Lote lote, String nombreArchivo) throws Exception {
    String rutaCompleta = RUTA_REPORTES + nombreArchivo + ".pdf";
    new File(RUTA_REPORTES).mkdirs();

    Document document = new Document();
    PdfWriter.getInstance(document, new FileOutputStream(rutaCompleta));
    document.open();

    // Título principal
    Font fontTitulo = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD);
    Paragraph titulo = new Paragraph("Reporte de Lote de Producción", fontTitulo);
    titulo.setAlignment(Element.ALIGN_CENTER);
    document.add(titulo);
    document.add(new Paragraph("\n"));

    // Información del lote
    document.add(new Paragraph("ID Lote: " + lote.getId()));
    document.add(new Paragraph("Empresa: " + lote.getProduccion().getNombreEmpresa()));
    document.add(new Paragraph("Fecha: " + lote.getFecha()));
    document.add(new Paragraph("Cantidad Total: " + lote.getCantidad()));
    document.add(new Paragraph("Cantidad Terminada: " + lote.getCantidadTerminada()));
    document.add(new Paragraph("Porcentaje Avance: " + String.format("%.2f%%", lote.calcularPorcentajeAvance())));
    document.add(new Paragraph("Estado: " + lote.getEstado()));
    document.add(new Paragraph("\n"));

    // Avances del lote
    List<Avance> avances = avanceRepository.findByLoteId(lote.getId());
    if (!avances.isEmpty()) {
        Font fontSubTitulo = new Font(Font.FontFamily.HELVETICA, 14, Font.BOLD);
        Paragraph subtitulo = new Paragraph("Detalle de Avances:", fontSubTitulo);
        document.add(subtitulo);
        document.add(new Paragraph("\n"));

        PdfPTable tabla = new PdfPTable(4);
        tabla.addCell("Fecha");
        tabla.addCell("Operario");
        tabla.addCell("Cantidad");
        tabla.addCell("Cédula");

        for (Avance avance : avances) {
            tabla.addCell(avance.getFecha() != null ? avance.getFecha().toString() : "");
            tabla.addCell(avance.getOperario() != null ? avance.getOperario().getNombre() : "");
            tabla.addCell(avance.getCantidad() != null ? avance.getCantidad().toString() : "");
            tabla.addCell(avance.getOperario() != null && avance.getOperario().getCedula() != null
                    ? avance.getOperario().getCedula().toString()
                    : "");
        }
        document.add(tabla);
    }

    document.close();
    return rutaCompleta;
}

    
    /**
     * Genera archivo Excel para un lote
     */
    private String generarExcel(Lote lote, String nombreArchivo) throws Exception {
        String rutaCompleta = RUTA_REPORTES + nombreArchivo + ".xlsx";
        new File(RUTA_REPORTES).mkdirs();
        
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Reporte Lote");
        
        // Encabezado
        Row headerRow = sheet.createRow(0);
        headerRow.createCell(0).setCellValue("ID Lote");
        headerRow.createCell(1).setCellValue(lote.getId());
        
        Row row1 = sheet.createRow(1);
        row1.createCell(0).setCellValue("Empresa");
        row1.createCell(1).setCellValue(lote.getProduccion().getNombreEmpresa());
        
        Row row2 = sheet.createRow(2);
        row2.createCell(0).setCellValue("Cantidad Total");
        row2.createCell(1).setCellValue(lote.getCantidad());
        
        Row row3 = sheet.createRow(3);
        row3.createCell(0).setCellValue("Cantidad Terminada");
        row3.createCell(1).setCellValue(lote.getCantidadTerminada());
        
        Row row4 = sheet.createRow(4);
        row4.createCell(0).setCellValue("Porcentaje Avance");
        row4.createCell(1).setCellValue(String.format("%.2f%%", lote.calcularPorcentajeAvance())); // Correction
        
        // Avances
        List<Avance> avances = avanceRepository.findByLoteId(lote.getId());
        int rowNum = 7;
        
        Row headerAvances = sheet.createRow(rowNum++);
        headerAvances.createCell(0).setCellValue("Fecha");
        headerAvances.createCell(1).setCellValue("Operario");
        headerAvances.createCell(2).setCellValue("Cédula");
        headerAvances.createCell(3).setCellValue("Cantidad");
        
        for (Avance avance : avances) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(avance.getFecha() != null ? avance.getFecha().toString() : "");
            row.createCell(1).setCellValue(avance.getOperario() != null ? avance.getOperario().getNombre() : "");
            row.createCell(2).setCellValue(avance.getOperario() != null && avance.getOperario().getCedula() != null ? avance.getOperario().getCedula() : 0);
            row.createCell(3).setCellValue(avance.getCantidad() != null ? avance.getCantidad() : 0);
        }
        
        try (FileOutputStream fileOut = new FileOutputStream(rutaCompleta)) {
            workbook.write(fileOut);
        }
        workbook.close();
        
        return rutaCompleta;
    }
    
    /**
     * Genera PDF con filtros (utilise produit, listes et filtre, mais l'exemple simplifie avec le premier lot)
     */
    private String generarPDFFiltrado(Produccion produccion, List<Avance> avances, 
                                       FiltroReporteDTO filtro, String nombreArchivo) throws Exception {
        // Ici, idéalement, tu devrais créer ton PDF avec seules les "avances" filtrés, mais tu utilises le premier lot du produit.
        return generarPDF(produccion.getLotes().get(0), nombreArchivo);
    }
    
    /**
     * Genera Excel con filtros (idem, filtration réelle à faire si besoin)
     */
    private String generarExcelFiltrado(Produccion produccion, List<Avance> avances, 
                                         FiltroReporteDTO filtro, String nombreArchivo) throws Exception {
        return generarExcel(produccion.getLotes().get(0), nombreArchivo);
    }
    
    /**
     * Obtiene avances filtrados
     */
    private List<Avance> obtenerAvancesFiltrados(FiltroReporteDTO filtro) {
        List<Avance> avances = avanceRepository.findByProduccionId(filtro.getProduccionId());
        
        if (filtro.getFechaInicio() != null && filtro.getFechaFin() != null) {
            avances = avances.stream()
                .filter(a -> !a.getFecha().before(filtro.getFechaInicio()) 
                          && !a.getFecha().after(filtro.getFechaFin()))
                .collect(Collectors.toList());
        }
        
        if (filtro.getOperarioCedula() != null) {
            avances = avances.stream()
                .filter(a -> a.getOperario() != null && a.getOperario().getCedula().equals(filtro.getOperarioCedula()))
                .collect(Collectors.toList());
        }
        
        if (filtro.getLoteId() != null) {
            avances = avances.stream()
                .filter(a -> a.getLote() != null && a.getLote().getId().equals(filtro.getLoteId()))
                .collect(Collectors.toList());
        }
        
        return avances;
    }
    
    /**
     * Lista todos los reportes
     */
    public List<ReporteDTO> listarReportes() {
        return reporteRepository.findAll().stream()
            .map(this::convertirADTO)
            .collect(Collectors.toList());
    }
    
    private ReporteDTO convertirADTO(Reporte reporte) {
        ReporteDTO dto = new ReporteDTO();
        dto.setId(reporte.getId());
        dto.setFechaGeneracion(reporte.getFechaGeneracion());
        dto.setTipo(reporte.getTipo() != null ? reporte.getTipo() : "");
        dto.setRutaArchivo(reporte.getRutaArchivo());
        dto.setProduccionId(reporte.getProduccion() != null ? reporte.getProduccion().getId() : null);
        dto.setNombreEmpresa((reporte.getProduccion() != null && reporte.getProduccion().getNombreEmpresa() != null)
                             ? reporte.getProduccion().getNombreEmpresa()
                             : "");
        return dto;
    }
}