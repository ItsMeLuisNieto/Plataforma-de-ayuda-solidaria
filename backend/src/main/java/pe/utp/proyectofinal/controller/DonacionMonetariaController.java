package pe.utp.proyectofinal.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import pe.utp.proyectofinal.dto.DonacionMonetariaRequest;
import pe.utp.proyectofinal.entity.DonacionMonetaria;
import pe.utp.proyectofinal.service.DonacionMonetariaService;

@RestController
@RequestMapping("/api/donaciones-monetarias")
public class DonacionMonetariaController {

    private final DonacionMonetariaService servicio;

    public DonacionMonetariaController(DonacionMonetariaService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public List<DonacionMonetaria> listar(@RequestParam(required = false) String estado) {
        return servicio.listarPorEstado(estado);
    }

    @GetMapping("/{id}")
    public DonacionMonetaria buscar(@PathVariable Long id) {
        return servicio.buscar(id);
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> registrar(
            @Valid @RequestBody DonacionMonetariaRequest request) {
        DonacionMonetaria donacion = servicio.registrar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(respuesta(
                "Donación monetaria registrada. Estado: " + donacion.getEstado(), donacion));
    }

    @PostMapping("/{id}/verificar")
    public ResponseEntity<Map<String, Object>> verificar(@PathVariable Long id,
                                                         Authentication authentication) {
        return ResponseEntity.ok(respuesta(
                "Donación monetaria verificada; el progreso de la campaña fue actualizado.",
                servicio.verificar(id, authentication)));
    }

    @PostMapping("/{id}/rechazar")
    public ResponseEntity<Map<String, Object>> rechazar(@PathVariable Long id,
                                                        @RequestBody(required = false) Map<String, String> body,
                                                        Authentication authentication) {
        String motivo = body != null ? body.get("motivo") : null;
        return ResponseEntity.ok(respuesta("Donación monetaria rechazada.",
                servicio.rechazar(id, motivo, authentication)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        servicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    private Map<String, Object> respuesta(String mensaje, DonacionMonetaria donacion) {
        Map<String, Object> response = new HashMap<>();
        response.put("exito", true);
        response.put("mensaje", mensaje);
        response.put("data", donacion);
        return response;
    }
}
