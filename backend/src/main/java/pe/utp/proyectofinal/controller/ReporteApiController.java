package pe.utp.proyectofinal.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import pe.utp.proyectofinal.dto.ReporteDTO;
import pe.utp.proyectofinal.service.ReporteService;

/** Datos de los KPIs y movimientos para la SPA de React. */
@RestController
@RequestMapping("/api/reportes") // Controlador REST para manejar las operaciones relacionadas con los reportes
public class ReporteApiController {

    private final ReporteService reporteService; // Inyección de dependencia del servicio de reportes

    public ReporteApiController(ReporteService reporteService) {
        this.reporteService = reporteService;
    } // Constructor que inyecta la dependencia de ReporteService

    @GetMapping("/kpis")
    public ReporteDTO kpis() {
        return reporteService.obtenerKpis();
    } // Mapea para la ruta "/api/reportes/kpis" y devuelve los KPIs del sistema

    @GetMapping("/movimientos")
    public List<ReporteDTO> movimientos() {
        return reporteService.obtenerMovimientos();
    } // Mapea para la ruta "/api/reportes/movimientos" y devuelve una lista de movimientos del sistema
}
