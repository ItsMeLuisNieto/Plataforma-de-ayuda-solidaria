package pe.utp.proyectofinal.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import pe.utp.proyectofinal.dto.ReporteDTO;
import pe.utp.proyectofinal.service.ReporteService;

/** Datos de los KPIs y movimientos para la SPA de React. */
@RestController
@RequestMapping("/api/reportes")
public class ReporteApiController {

    private final ReporteService reporteService;

    public ReporteApiController(ReporteService reporteService) {
        this.reporteService = reporteService;
    }

    @GetMapping("/kpis")
    public ReporteDTO kpis() {
        return reporteService.obtenerKpis();
    }

    @GetMapping("/movimientos")
    public List<ReporteDTO> movimientos() {
        return reporteService.obtenerMovimientos();
    }
}
