package pe.utp.proyectofinal.controller;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import jakarta.validation.Valid;
import pe.utp.proyectofinal.dto.RegistroRequest;
import pe.utp.proyectofinal.exception.BusinessException;
import pe.utp.proyectofinal.service.UsuarioService;

@Controller
public class AuthController { // Encargado de recibir peticiones HTTP y devolver vistas

    private final UsuarioService usuarioService; //Dependencia que se encarga de la lógica de negocio relacionada con los usuarios

    public AuthController(UsuarioService usuarioService) { // Constructor que inyecta la dependencia de UsuarioService
        this.usuarioService = usuarioService;
    }

    @PostMapping("/registrar") // Mapea las solicitudes POST a la ruta "/registrar" 
    public String registrarUsuario(@Valid @ModelAttribute RegistroRequest request, BindingResult result) {
        if (result.hasErrors()) {
            return "redirect:/registro?error=" + mapearError(result);
        } // Si hay errores de validación en el objeto RegistroRequest, te redirige de vuelta a /registro y te muestra un mensaje de error.

        try { // Intenta registrar un nuevo usuario
            usuarioService.registrar(request); // Llama al método registrar del servicio de usuario para registrar un nuevo usuario
            return "redirect:/login"; // Si sale todo bien, te redirige a la página de login.
        } catch (BusinessException ex) { // Si ocurre errores personalizados de negocio.
            return "redirect:/registro?error=" + ex.getCode();// te da una alerta si el correo ya existe
        } catch (DataIntegrityViolationException ex) { // Si ocurre una  violación de integridad de datos.
            return "redirect:/registro?error=nombre_exists"; // te da una alerta si el nombre ya existe
        } 
    }

    private String mapearError(BindingResult result) { //Metodo privado que mapea los errores técnicos de Spring.
        if (result.hasFieldErrors("email")) { //error en el campo email
            return "null_email";
        }
        if (result.hasFieldErrors("nombre")) { //error en el campo nombre
            return "invalid_name";
        }
        return "pass_mismatch"; //si el error corresponde a otro campo
    }
}
