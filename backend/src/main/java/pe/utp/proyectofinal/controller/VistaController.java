package pe.utp.proyectofinal.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Rutas que antes renderizaban plantillas Thymeleaf. Ahora la interfaz es la SPA
 * de React (index.html dentro de static/), así que estas URLs delegan en ella.
 * Las rutas de la API (/api/**), /csrf, /login (POST), /registrar, /login/google
 * y /reportes/exportar/** siguen siendo manejadas por Spring.
 */
@Controller
public class VistaController {

    @GetMapping({"/kallpa-solidary", "/sobre-nosotros", "/reportes",
            "/login", "/registro", "/donar-ahora", "/donaciones", "/donaciones-monetarias"})
    public String spa() {
        return "forward:/index.html";
    }

    @GetMapping({"/ver-voluntario", "/donar-bienes"})
    public String redirigirDonar() {
        return "redirect:/campanas";
    }

    @GetMapping("/eventos")
    public String irEventos() {
        return "redirect:/campanas#events";
    }

    @GetMapping("/ver-campanas")
    public String verCampanas() {
        return "redirect:/campanas#campaigns";
    }
}
