package pe.utp.proyectofinal.service;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pe.utp.proyectofinal.dto.ReporteDTO;
import pe.utp.proyectofinal.entity.Campana;
import pe.utp.proyectofinal.entity.Donacion;
import pe.utp.proyectofinal.entity.DonacionMonetaria;
import pe.utp.proyectofinal.repository.CampanaRepository;
import pe.utp.proyectofinal.repository.DonacionMonetariaRepository;
import pe.utp.proyectofinal.repository.DonacionRepository;

@Service
public class ReporteService {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter FORMATO_FECHA_SOLO = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final CampanaRepository campanaRepository;
    private final DonacionRepository donacionRepository;
    private final DonacionMonetariaRepository donacionMonetariaRepository;

    public ReporteService(CampanaRepository campanaRepository,
                          DonacionRepository donacionRepository,
                          DonacionMonetariaRepository donacionMonetariaRepository) {
        this.campanaRepository = campanaRepository;
        this.donacionRepository = donacionRepository;
        this.donacionMonetariaRepository = donacionMonetariaRepository;
    }

    @Transactional(readOnly = true)
    public ReporteDTO obtenerKpis() {
        List<Campana> campanas = campanaRepository.findAll();
        ReporteDTO kpis = new ReporteDTO();
        kpis.setTotalMontoRecaudado(donacionMonetariaRepository.sumarVerificado());
        kpis.setTotalCampanasActivas(campanas.size());
        kpis.setTotalBeneficiariosAtendidos(campanas.stream()
                .mapToInt(Campana::getBeneficiarios)
                .sum());
        kpis.setTotalBienesStock(donacionRepository.findByEstado("CONFIRMADO").stream()
                .mapToInt(Donacion::getCantidad)
                .sum());
        return kpis;
    }

    @Transactional(readOnly = true)
    public List<ReporteDTO> obtenerMovimientos() {
        List<ReporteDTO> movimientos = new ArrayList<>();

        donacionRepository.findByEstado("CONFIRMADO").stream()
                .map(this::mapearDonacion)
                .forEach(movimientos::add);

        donacionMonetariaRepository.findByEstadoOrderByFechaRegistroDesc("VERIFICADO").stream()
                .map(this::mapearDonacionMonetaria)
                .forEach(movimientos::add);

        movimientos.sort(Comparator.comparing(ReporteDTO::getFecha).reversed());
        return movimientos;
    }

    private ReporteDTO mapearDonacionMonetaria(DonacionMonetaria donacion) {
        ReporteDTO dto = new ReporteDTO();
        dto.setIdTransaccion(donacion.getId());
        dto.setFecha(donacion.getFechaDonacion() == null
                ? ""
                : donacion.getFechaDonacion().format(FORMATO_FECHA_SOLO));
        dto.setCampanaTitulo(donacion.getCampanaTitulo() != null
                ? donacion.getCampanaTitulo()
                : "Donación " + donacion.getMetodoPago());
        dto.setDistrito(donacion.getCampana() != null ? donacion.getCampana().getUbicacion() : "-");
        dto.setTipoDonacion("Monetaria");
        dto.setValorMonto("S/ " + donacion.getMonto().toPlainString());
        dto.setEstado(donacion.getEstado());
        return dto;
    }

    private ReporteDTO mapearDonacion(Donacion donacion) {
        ReporteDTO dto = new ReporteDTO();
        dto.setIdTransaccion(donacion.getId());
        dto.setFecha(donacion.getFechaIngreso() == null ? "" : donacion.getFechaIngreso().format(FORMATO_FECHA));
        dto.setCampanaTitulo(donacion.getCampana() != null ? (donacion.getCampana().getNombre() != null ? donacion.getCampana().getNombre() : donacion.getCampana().getTitulo()) : donacion.getProducto());
        dto.setDistrito(donacion.getCampana() != null ? donacion.getCampana().getUbicacion() : "-");
        dto.setTipoDonacion("Bienes");
        dto.setValorMonto(donacion.getCantidad() + (donacion.getCantidad() == 1 ? " unidad" : " unidades") + " (" + donacion.getProducto() + ")");
        dto.setEstado(donacion.getEstado());
        return dto;
    }
}

