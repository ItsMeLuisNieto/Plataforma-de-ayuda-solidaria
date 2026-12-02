package pe.utp.proyectofinal.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import pe.utp.proyectofinal.dto.GoogleUserDTO;
import pe.utp.proyectofinal.entity.Usuario;
import pe.utp.proyectofinal.service.GoogleAuthService;
import pe.utp.proyectofinal.service.UsuarioService;

@RestController
public class GoogleAuthController {

    private final GoogleAuthService googleAuthService; // Inyección de dependencia del servicio de autenticación con Google
    private final UsuarioService usuarioService; // Inyección de dependencia del servicio de gestión de usuarios
    private final UserDetailsService userDetailsService; // Inyección de dependencia del servicio de detalles de usuario

    public GoogleAuthController(GoogleAuthService googleAuthService,
                                UsuarioService usuarioService,
                                UserDetailsService userDetailsService) { 
        this.googleAuthService = googleAuthService;
        this.usuarioService = usuarioService;
        this.userDetailsService = userDetailsService;
    } // Constructor que inyecta las dependencias de GoogleAuthService, UsuarioService y UserDetailsService

    @PostMapping("/login/google") 
    public ResponseEntity<?> loginConGoogle(@RequestBody Map<String, String> payload,
                                            HttpServletRequest request) { 
        GoogleUserDTO googleUser = googleAuthService.verificar(payload.get("token")); // Verifica el token de Google y obtiene la información del usuario
        if (googleUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Token inválido"));
        } // Si el token es inválido, devuelve un error de autenticación

        // Busca al usuario en la base de datos por su correo electrónico
        Usuario usuario = usuarioService.buscarPorEmail(googleUser.email()).orElse(null); 
        Map<String, Object> respuesta = new HashMap<>(); // Crea un mapa para la respuesta que se enviará al cliente

        if (usuario == null) {
            respuesta.put("accion", "completar_registro");
            respuesta.put("email", googleUser.email());
            respuesta.put("nombre", googleUser.nombre());
            return ResponseEntity.ok(respuesta);
        } // Si el usuario no existe en la base de datos, te indicara que debe completar el registro

        // Crea un token de autenticación con los detalles del usuario
        UserDetails userDetails = userDetailsService.loadUserByUsername(usuario.getEmail());
        UsernamePasswordAuthenticationToken authToken =
                new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities()); 

        // Establece el contexto de seguridad con el token de autenticación creado
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authToken);
        SecurityContextHolder.setContext(context); 

        // Guarda el contexto de seguridad en la sesión HTTP
        HttpSession session = request.getSession(true);
        session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, context); 

        // Devuelve una respuesta indicando que el inicio de sesión fue exitoso
        respuesta.put("accion", "login_exitoso");
        return ResponseEntity.ok(respuesta); 
    }
}
