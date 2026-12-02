package pe.utp.proyectofinal.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import pe.utp.proyectofinal.entity.RecepcionDonacion;
import pe.utp.proyectofinal.service.RecepcionDonacionService;

@RestController
@RequestMapping("/api/recepcion-donaciones") // Controlador REST para manejar las operaciones relacionadas con la recepción de donaciones
public class RecepcionDonacionController {

    private final RecepcionDonacionService recepcionDonacionService; // Inyección de dependencia del servicio de recepción de donaciones

    public RecepcionDonacionController(RecepcionDonacionService recepcionDonacionService) {
        this.recepcionDonacionService = recepcionDonacionService;
    }// Constructor que inyecta la dependencia de RecepcionDonacionService

    @GetMapping
    public List<RecepcionDonacion> listar() {
        return recepcionDonacionService.listar();
    } // Mapea para la ruta "/api/recepcion-donaciones" y devuelve una lista de recepciones de donaciones

    @GetMapping("/pendientes")
    public List<RecepcionDonacion> listarPendientes() {
        return recepcionDonacionService.listarPendientes();
    } // Mapea para la ruta "/api/recepcion-donaciones/pendientes" y devuelve una lista de recepciones de donaciones pendientes

    @PostMapping("/{id}/confirmar")
    public ResponseEntity<Map<String, Object>> confirmar(@PathVariable Long id, Authentication authentication) {
        RecepcionDonacion recepcion = recepcionDonacionService.confirmar(id, authentication); 
        Map<String, Object> response = new HashMap<>();// Crea un mapa para la respuesta
        response.put("exito", true); // Indica que la operación fue exitosa
        response.put("mensaje", "Donación confirmada correctamente"); // Agrega un mensaje de éxito a la respuesta
        response.put("data", recepcion); // Agrega la información de la recepción de donación confirmada a la respuesta
        return ResponseEntity.ok(response);
    } // Mapea para la ruta "/api/recepcion-donaciones/{id}/confirmar" y confirma una recepción de donación

    @PostMapping("/{id}/rechazar")
    public ResponseEntity<Map<String, Object>> rechazar(@PathVariable Long id,
                                                        @RequestBody(required = false) Map<String, String> body,
                                                        Authentication authentication) {
        String motivo = body != null ? body.get("motivo") : null;
        RecepcionDonacion recepcion = recepcionDonacionService.rechazar(id, motivo, authentication);
        Map<String, Object> response = new HashMap<>();
        response.put("exito", true);
        response.put("mensaje", "Donación rechazada");
        response.put("data", recepcion);
        return ResponseEntity.ok(response);
    } // Mapea para la ruta "/api/recepcion-donaciones/{id}/rechazar" y rechaza una recepción de donación, opcionalmente con un motivo 
}
