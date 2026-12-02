package pe.utp.proyectofinal.controller;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.lowagie.text.DocumentException;

import pe.utp.proyectofinal.dto.ReporteDTO;
import pe.utp.proyectofinal.service.ReporteService;
import pe.utp.proyectofinal.util.ReporteExportUtil;

@RestController
@RequestMapping("/reportes") // Controlador REST para manejar las operaciones relacionadas con la exportación de reportes
public class ReporteExportController {

    private final ReporteService reporteService; // Inyección de dependencia del servicio de reportes

    public ReporteExportController(ReporteService reporteService) {
        this.reporteService = reporteService;
    } // Constructor que inyecta la dependencia de ReporteService

    @GetMapping("/exportar/excel") // Mapea para la ruta "/reportes/exportar/excel" y exporta los KPIs y movimientos a un archivo Excel
    public ResponseEntity<InputStreamResource> exportarExcel(Authentication authentication) throws IOException {
        if (!esAdmin(authentication)) {
            return ResponseEntity.status(403).build();
        }// Verifica si el usuario autenticado tiene el rol de administrador; si no, devuelve un estado 403 (Prohibido)
        
        // Obtiene los KPIs y movimientos del servicio de reportes
        ReporteDTO kpis = reporteService.obtenerKpis();
        List<ReporteDTO> movimientos = reporteService.obtenerMovimientos();
        
        // Exporta los KPIs y movimientos a un archivo Excel utilizando la utilidad ReporteExportUtil
        ByteArrayInputStream bis = ReporteExportUtil.exportarExcel(kpis, movimientos);
        
        // Genera un nombre de archivo único basado en la fecha y hora actual
        String filename = "Reporte_Kallpa_Solidary_" + new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date()) + ".xlsx";
        
        // Configura los encabezados de la respuesta para indicar que se trata de un archivo adjunto con el nombre generado
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Disposition", "attachment; filename=" + filename);
        
        return ResponseEntity 
                .ok() // Devuelve un estado 200 (OK) en la respuesta
                .headers(headers) // Agrega los encabezados configurados a la respuesta
                // Establece el tipo de contenido como archivo Excel
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(new InputStreamResource(bis)); // Devuelve el archivo Excel como un recurso de entrada en la respuesta
    } 

    @GetMapping("/exportar/pdf") // Mapea para la ruta "/reportes/exportar/pdf" y exporta los KPIs y movimientos a un archivo PDF
    public ResponseEntity<InputStreamResource> exportarPDF(Authentication authentication) throws DocumentException, IOException {
        if (!esAdmin(authentication)) {
            return ResponseEntity.status(403).build();
        } // Verifica si el usuario autenticado tiene el rol de administrador; si no, devuelve un estado 403 (Prohibido)
        
        // Obtiene los KPIs y movimientos del servicio de reportes
        ReporteDTO kpis = reporteService.obtenerKpis();
        List<ReporteDTO> movimientos = reporteService.obtenerMovimientos();
        
        // Exporta los KPIs y movimientos a un archivo PDF utilizando la utilidad ReporteExportUtil
        ByteArrayInputStream bis = ReporteExportUtil.exportarPDF(kpis, movimientos);
        
        // Genera un nombre de archivo único basado en la fecha y hora actual
        String filename = "Reporte_Kallpa_Solidary_" + new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date()) + ".pdf";
        
        // Configura los encabezados de la respuesta para indicar que se trata de un archivo adjunto con el nombre generado
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Disposition", "attachment; filename=" + filename);
        
        return ResponseEntity
                .ok() //  Devuelve un estado 200 (OK) en la respuesta
                .headers(headers) // Agrega los encabezados configurados a la respuesta
                .contentType(MediaType.APPLICATION_PDF) // Establece el tipo de contenido como archivo PDF
                .body(new InputStreamResource(bis)); // Devuelve el archivo PDF como un recurso de entrada en la respuesta
    }

    private boolean esAdmin(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        } // Verifica si el objeto de autenticación es nulo o no está autenticado; si es así, devuelve false
        if ("anonymousUser".equals(authentication.getName())) {
            return false;
        } // Verifica si el nombre del usuario autenticado es "anonymousUser"; si es así, devuelve false
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
    }
}
