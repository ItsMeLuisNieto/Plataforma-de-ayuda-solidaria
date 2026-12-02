package pe.utp.proyectofinal.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import pe.utp.proyectofinal.dto.TestimonioRequest;
import pe.utp.proyectofinal.entity.Testimonio;
import pe.utp.proyectofinal.service.TestimonioService;

@RestController
@RequestMapping("/api/testimonios") // Controlador REST para manejar las operaciones relacionadas con los testimonios
public class TestimoniosController {

    private final TestimonioService testimonioService; // Inyección de dependencia del servicio de testimonios

    public TestimoniosController(TestimonioService testimonioService) {
        this.testimonioService = testimonioService;
    } // Constructor que inyecta la dependencia de TestimonioService

    @GetMapping
    public List<Testimonio> obtenerTestimonios() {
        return testimonioService.listar();
    } // Mapea para la ruta "/api/testimonios" y devuelve una lista de testimonios

    @GetMapping("/{id}")
    public Testimonio obtenerTestimonio(@PathVariable Long id) {
        return testimonioService.buscar(id);
    } // Mapea para la ruta "/api/testimonios/{id}" y devuelve un testimonio específico

    @PostMapping // Mapea para la ruta "/api/testimonios" y crea un nuevo testimonio
    @ResponseStatus(HttpStatus.CREATED)
    public Testimonio agregarTestimonio(@Valid @RequestBody TestimonioRequest request) {
        return testimonioService.crear(request);
    } // Devolviendo el testimonio creado con un estado HTTP 

    @PutMapping("/{id}")
    public Testimonio actualizarTestimonio(@PathVariable Long id,
                                                   @Valid @RequestBody TestimonioRequest request) {
        return testimonioService.actualizar(id, request);
    } // Mapea para la ruta "/api/testimonios/{id}" y actualiza un testimonio existente, devolviendo el testimonio actualizado

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminarTestimonio(@PathVariable Long id) {
        testimonioService.eliminar(id);
    } // Mapea para la ruta "/api/testimonios/{id}" y elimina un testimonio existente, devolviendo un estado HTTP 204 (No Content)
}
