package pe.utp.proyectofinal.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import pe.utp.proyectofinal.dto.CampanaRequest;
import pe.utp.proyectofinal.entity.Campana;
import pe.utp.proyectofinal.service.CampanaService;

@RestController
@RequestMapping("/api/campanas") // Mapea para la ruta "/api/campanas"
public class CampanaApiController {

    private final CampanaService campanaService; // Inyección de dependencia del servicio de campaña

    public CampanaApiController(CampanaService campanaService) { // Constructor que inyecta la dependencia de CampanaService
        this.campanaService = campanaService;
    }

    @GetMapping 
    public List<Campana> listar() { 
        return campanaService.listar();
    } // Mapea para la ruta "/api/campanas" y devuelve una lista de campañas

    @GetMapping("/{id}")
    public Campana buscar(@PathVariable Long id) {
        return campanaService.buscar(id);
    } //devuelve segun el id

    @PostMapping
    public ResponseEntity<?> crear(@Valid @RequestBody CampanaRequest request, BindingResult result) { 
        if (result.hasErrors()) { 
            Map<String, String> errores = new HashMap<>();
            result.getFieldErrors().forEach(err -> errores.put(err.getField(), err.getDefaultMessage()));
            return ResponseEntity.badRequest().body(errores);
        }// Si hay errores de validación en el objeto CampanaRequest, devuelve un mapa con los errores
        try {// Intenta crear una nueva campaña
            Campana creada = campanaService.crear(request); // Llama al método crear del servicio de campaña para crear una nueva campaña
            return ResponseEntity.status(HttpStatus.CREATED).body(creada); // Si sale todo bien, se crea la campaña
        } catch (Exception ex) { // Si ocurre un error, devuelve un mapa con el mensaje de error
            Map<String, String> error = new HashMap<>(); 
            error.put("error", ex.getMessage());
            return ResponseEntity.badRequest().body(error); 
        }
    }

    @PutMapping("/{id}") 
    public ResponseEntity<?> actualizar(@PathVariable Long id, @Valid @RequestBody CampanaRequest request, BindingResult result) {
        if (result.hasErrors()) { // Si hay errores de validación en el objeto CampanaRequest, devuelve un mapa con los errores
            Map<String, String> errores = new HashMap<>();
            result.getFieldErrors().forEach(err -> errores.put(err.getField(), err.getDefaultMessage()));
            return ResponseEntity.badRequest().body(errores);
        }
        try { // Intenta actualizar una campaña existente
            Campana actualizada = campanaService.actualizar(id, request); //metodo de actualizacion de la campaña
            return ResponseEntity.ok(actualizada);
        } catch (Exception ex) { // Si ocurre un error, devuelve un mapa con el mensaje de error
            Map<String, String> error = new HashMap<>();
            error.put("error", ex.getMessage()); 
            return ResponseEntity.badRequest().body(error); 
        } 
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        campanaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }// Mapea para la eliminación la campaña correspondiente al id
}
