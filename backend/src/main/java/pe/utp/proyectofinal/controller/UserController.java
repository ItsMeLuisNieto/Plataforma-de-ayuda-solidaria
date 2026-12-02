package pe.utp.proyectofinal.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import pe.utp.proyectofinal.service.UsuarioService;

@RestController
public class UserController {

    private final UsuarioService usuarioService; // Inyección de dependencia del servicio de usuarios

    public UserController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    } // Constructor que inyecta la dependencia de UsuarioService

    @GetMapping("/api/usuario/actual") // Mapea para la ruta "/api/usuario/actual" y devuelve la información del usuario autenticado
    public ResponseEntity<?> obtenerUsuarioActual(Authentication authentication) {
        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getName())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "No autenticado"));
        } // Verifica si el objeto de autenticación es nulo, no está autenticado o es un usuario anónimo; 
        // si es así, devuelve un error de autenticación

        // Obtiene la información del usuario autenticado utilizando el servicio de usuarios y devuelve la respuesta
        return ResponseEntity.ok(usuarioService.obtenerActual(authentication.getName()));
    }
}
