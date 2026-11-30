package pe.utp.proyectofinal.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pe.utp.proyectofinal.dto.DonacionMonetariaRequest;
import pe.utp.proyectofinal.entity.Campana;
import pe.utp.proyectofinal.entity.DonacionMonetaria;
import pe.utp.proyectofinal.exception.BusinessException;
import pe.utp.proyectofinal.exception.NotFoundException;
import pe.utp.proyectofinal.repository.CampanaRepository;
import pe.utp.proyectofinal.repository.DonacionMonetariaRepository;

/**
 * Registro de pagos QR y aprobación manual por ADMIN.
 * El progreso se recalcula desde las donaciones verificadas, nunca por incrementos.
 */
@Service
public class DonacionMonetariaService {

    private final DonacionMonetariaRepository repositorio;
    private final CampanaRepository campanaRepository;
    private final CampanaService campanaService;

    public DonacionMonetariaService(DonacionMonetariaRepository repositorio,
                                    CampanaRepository campanaRepository,
                                    CampanaService campanaService) {
        this.repositorio = repositorio;
        this.campanaRepository = campanaRepository;
        this.campanaService = campanaService;
    }

    @Transactional(readOnly = true)
    public List<DonacionMonetaria> listar() {
        return repositorio.findAllByOrderByFechaRegistroDesc();
    }

    @Transactional(readOnly = true)
    public List<DonacionMonetaria> listarPorEstado(String estado) {
        if (estado == null || estado.isBlank()) {
            return listar();
        }
        return repositorio.findByEstadoOrderByFechaRegistroDesc(estado.trim().toUpperCase());
    }

    @Transactional(readOnly = true)
    public DonacionMonetaria buscar(Long id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new NotFoundException("Donación monetaria no encontrada con id " + id));
    }

    @Transactional
    public DonacionMonetaria registrar(DonacionMonetariaRequest request) {
        if (request == null) {
            throw new BusinessException("Datos de la donación monetaria obligatorios");
        }

        Campana campana = campanaRepository.findById(request.getCampanaId())
                .orElseThrow(() -> new NotFoundException("Campaña no encontrada con id " + request.getCampanaId()));

        String metodo = request.getMetodoPago().trim().toUpperCase();
        String codigo = request.getCodigoOperacion().trim();
        if (repositorio.existsByCodigoOperacionAndMetodoPago(codigo, metodo)) {
            throw new BusinessException("codigo_duplicado",
                    "Ese código de operación ya fue registrado para " + metodo);
        }

        DonacionMonetaria donacion = new DonacionMonetaria();
        donacion.setNombreDonante(request.getNombreDonante().trim());
        donacion.setMonto(request.getMonto());
        donacion.setCodigoOperacion(codigo);
        donacion.setMetodoPago(metodo);
        donacion.setCampana(campana);
        donacion.setFechaDonacion(request.getFechaDonacion() != null
                ? request.getFechaDonacion()
                : LocalDate.now());
        donacion.setEstado("REGISTRADO");
        return repositorio.save(donacion);
    }

    /** Aprobación manual de un ADMIN: el pago pasa a contar para la campaña. */
    @Transactional
    public DonacionMonetaria verificar(Long id, Authentication authentication) {
        DonacionMonetaria donacion = buscar(id);
        if ("VERIFICADO".equalsIgnoreCase(donacion.getEstado())) {
            throw new BusinessException("ya_verificado", "La donación ya estaba verificada");
        }

        donacion.setEstado("VERIFICADO");
        donacion.setFechaVerificacion(LocalDateTime.now());
        donacion.setVerificadoPor(obtenerUsuario(authentication));
        repositorio.save(donacion);
        campanaService.recalcularPorcentaje(donacion.getCampanaId());
        return donacion;
    }

    @Transactional
    public DonacionMonetaria rechazar(Long id, String motivo, Authentication authentication) {
        DonacionMonetaria donacion = buscar(id);
        if ("RECHAZADO".equalsIgnoreCase(donacion.getEstado())) {
            throw new BusinessException("ya_rechazado", "La donación ya estaba rechazada");
        }

        donacion.setEstado("RECHAZADO");
        donacion.setFechaVerificacion(LocalDateTime.now());
        donacion.setVerificadoPor(obtenerUsuario(authentication));
        donacion.setReferenciaExterna(motivo != null && !motivo.isBlank() ? motivo.trim() : "Sin motivo especificado");
        repositorio.save(donacion);
        campanaService.recalcularPorcentaje(donacion.getCampanaId());
        return donacion;
    }

    @Transactional
    public void eliminar(Long id) {
        DonacionMonetaria donacion = buscar(id);
        repositorio.delete(donacion);
        campanaService.recalcularPorcentaje(donacion.getCampanaId());
    }

    @Transactional(readOnly = true)
    public BigDecimal totalVerificado() {
        return repositorio.sumarVerificado();
    }

    private String obtenerUsuario(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getName())) {
            return "Sistema";
        }
        return authentication.getName();
    }
}
