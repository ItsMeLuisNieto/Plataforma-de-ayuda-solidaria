package pe.utp.proyectofinal.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import pe.utp.proyectofinal.dto.DonacionRequest;
import pe.utp.proyectofinal.entity.Donacion;
import pe.utp.proyectofinal.service.DonacionService;

@RestController
@RequestMapping("/api/donaciones") // Controlador REST para manejar las operaciones relacionadas con las donaciones
public class DonacionController {

    private final DonacionService donacionService; // Inyección de dependencia del servicio de donaciones

    public DonacionController(DonacionService donacionService) {
        this.donacionService = donacionService;
    } // Constructor que inyecta la dependencia de DonacionService

    @GetMapping
    public List<Donacion> listarDonaciones() {
        return donacionService.listar();
    }// Mapea para la ruta "/api/donaciones" y devuelve una lista de donaciones

    @GetMapping("/{id}")
    public Donacion buscarDonacion(@PathVariable Long id) {
        return donacionService.buscar(id);
    }//devuelve segun el id

    @PostMapping
    public ResponseEntity<Map<String, Object>> registrarDonacion(
            @Valid @RequestBody DonacionRequest request) {
        Donacion nuevaDonacion = donacionService.registrar(request);

        Map<String, Object> response = new HashMap<>();
        response.put("exito", true);
        response.put("mensaje", "Donación y lote registrados correctamente");
        response.put("data", nuevaDonacion);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }// Mapea para la ruta "/api/donaciones" y registra una nueva donación

    @PutMapping("/{id}")
    public Donacion actualizarDonacion(@PathVariable Long id, @Valid @RequestBody DonacionRequest request) {
        return donacionService.actualizar(id, request);
    }// Mapea para la ruta "/api/donaciones/{id}" y actualiza una donación existente

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarDonacion(@PathVariable Long id) {
        donacionService.eliminar(id);
        return ResponseEntity.noContent().build();
    }// Mapea para la ruta "/api/donaciones/{id}" y elimina una donación existente  
}

