package pe.utp.proyectofinal.config;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import pe.utp.proyectofinal.entity.Campana;
import pe.utp.proyectofinal.entity.Donacion;
import pe.utp.proyectofinal.entity.DonacionMonetaria;
import pe.utp.proyectofinal.entity.RecepcionDonacion;
import pe.utp.proyectofinal.entity.Testimonio;
import pe.utp.proyectofinal.repository.CampanaRepository;
import pe.utp.proyectofinal.repository.DonacionMonetariaRepository;
import pe.utp.proyectofinal.repository.DonacionRepository;
import pe.utp.proyectofinal.repository.RecepcionDonacionRepository;
import pe.utp.proyectofinal.repository.TestimonioRepository;
import pe.utp.proyectofinal.service.CampanaService;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner cargarDatosIniciales(CampanaRepository campanaRepository,
                                                  TestimonioRepository testimonioRepository,
                                                  DonacionRepository donacionRepository,
                                                  RecepcionDonacionRepository recepcionDonacionRepository,
                                                   DonacionMonetariaRepository donacionMonetariaRepository,
                                                   CampanaService campanaService) {
        return args -> {
            if (campanaRepository.count() == 0) {
                campanaRepository.save(crearCampana(
                        "Canasta de alimentos",
                        "Aportamos kits básicos para familias vulnerables.",
                        7, 12, "San Martín de Porres", 240, 18000));
                campanaRepository.save(crearCampana(
                        "Ropa y abrigo",
                        "Recibimos prendas, mochilas y calzado para niños.",
                        14, 58, "El Agustino", 180, 1300));
                campanaRepository.save(crearCampana(
                        "Material escolar",
                        "Apoyamos a estudiantes con cuadernos y uniformes.",
                        21, 81, "Surco", 310, 24500));
            }

            if (testimonioRepository.count() == 0) {
                testimonioRepository.save(crearTestimonio(
                        "Luna Torres", "Donante",
                        "Increíble la transparencia con la que entregan la ayuda humanitaria en cada campaña."));
                testimonioRepository.save(crearTestimonio(
                        "Enrique Lee", "Voluntario",
                        "Ser parte de los voluntariados me ha permitido ver el impacto real en las comunidades."));
            }

            if (donacionRepository.count() == 0) {
                List<Campana> campanas = campanaRepository.findAll();
                Campana cAlimentos = campanas.stream()
                        .filter(c -> {
                            String nombre = c.getNombre() != null ? c.getNombre() : c.getTitulo();
                            return nombre != null && nombre.toLowerCase().contains("alimento");
                        })
                        .findFirst().orElse(!campanas.isEmpty() ? campanas.get(0) : null);
                Campana cRopa = campanas.stream()
                        .filter(c -> {
                            String nombre = c.getNombre() != null ? c.getNombre() : c.getTitulo();
                            return nombre != null && nombre.toLowerCase().contains("ropa");
                        })
                        .findFirst().orElse(cAlimentos);
                Campana cEscolar = campanas.stream()
                        .filter(c -> {
                            String nombre = c.getNombre() != null ? c.getNombre() : c.getTitulo();
                            return nombre != null && nombre.toLowerCase().contains("escolar");
                        })
                        .findFirst().orElse(cAlimentos);

                Donacion d1 = donacionRepository.save(crearDonacion("LOTE-1001", "Supermercado MegaPerú", "Arroz", 150, "CONFIRMADO", cAlimentos));
                Donacion d2 = donacionRepository.save(crearDonacion("LOTE-1002", "Textiles Andinos SAC", "Ropa infantil", 80, "CONFIRMADO", cRopa));
                Donacion d3 = donacionRepository.save(crearDonacion("LOTE-1003", "Panadería Dulce Vida", "Pan", 60, "CONFIRMADO", cAlimentos));
                Donacion d4 = donacionRepository.save(crearDonacion("LOTE-1004", "Farmacia Salud Total", "Productos de higiene", 45, "CONFIRMADO", cAlimentos));
                Donacion d5 = donacionRepository.save(crearDonacion("LOTE-1005", "Librería El Saber", "Cuadernos y útiles escolares", 120, "CONFIRMADO", cEscolar));
                Donacion d6 = donacionRepository.save(crearDonacion("LOTE-1006", "Comunidad Vecinal Los Olivos", "Leche en polvo", 90, "CONFIRMADO", cAlimentos));
                Donacion d7 = donacionRepository.save(crearDonacion("LOTE-1007", "Calzados Norte SAC", "Calzado escolar", 65, "CONFIRMADO", cRopa));

                if (recepcionDonacionRepository.count() == 0) {
                    crearRecepcion(d1, cAlimentos, recepcionDonacionRepository);
                    crearRecepcion(d2, cRopa, recepcionDonacionRepository);
                    crearRecepcion(d3, cAlimentos, recepcionDonacionRepository);
                    crearRecepcion(d4, cAlimentos, recepcionDonacionRepository);
                    crearRecepcion(d5, cEscolar, recepcionDonacionRepository);
                    crearRecepcion(d6, cAlimentos, recepcionDonacionRepository);
                    crearRecepcion(d7, cRopa, recepcionDonacionRepository);
                }
            }

            // Donaciones monetarias de ejemplo para que las barras muestren avance real.
            if (donacionMonetariaRepository.count() == 0) {
                List<Campana> campanasMonetarias = campanaRepository.findAll();
                Campana cAlimentos = buscarCampana(campanasMonetarias, "alimento");
                Campana cRopa = buscarCampana(campanasMonetarias, "ropa");
                Campana cEscolar = buscarCampana(campanasMonetarias, "escolar");

                donacionMonetariaRepository.save(crearMonetaria("María Rojas", "5400.00", "123456", "YAPE", cAlimentos, "VERIFICADO"));
                donacionMonetariaRepository.save(crearMonetaria("Asociación Nueva Vida", "650.00", "654321", "PLIN", cRopa, "VERIFICADO"));
                donacionMonetariaRepository.save(crearMonetaria("Carlos Mendoza", "12250.00", "987654", "YAPE", cEscolar, "VERIFICADO"));
                donacionMonetariaRepository.save(crearMonetaria("Lucía Paredes", "100.00", "111222", "PLIN", cAlimentos, "REGISTRADO"));

                for (Campana campana : campanasMonetarias) {
                    campanaService.recalcularPorcentaje(campana.getId());
                }
            }
        };
    }

    private Campana buscarCampana(List<Campana> campanas, String texto) {
        return campanas.stream()
                .filter(c -> {
                    String nombre = c.getNombre() != null ? c.getNombre() : c.getTitulo();
                    return nombre != null && nombre.toLowerCase().contains(texto);
                })
                .findFirst()
                .orElse(campanas.isEmpty() ? null : campanas.get(0));
    }

    private DonacionMonetaria crearMonetaria(String donante, String monto, String codigo,
                                             String metodo, Campana campana, String estado) {
        DonacionMonetaria donacion = new DonacionMonetaria();
        donacion.setNombreDonante(donante);
        donacion.setMonto(new BigDecimal(monto));
        donacion.setCodigoOperacion(codigo);
        donacion.setMetodoPago(metodo);
        donacion.setCampana(campana);
        donacion.setFechaDonacion(LocalDate.now().minusDays(2L));
        donacion.setFechaRegistro(LocalDateTime.now().minusDays(2L));
        donacion.setEstado(estado);
        if ("VERIFICADO".equals(estado)) {
            donacion.setFechaVerificacion(LocalDateTime.now().minusDays(1L));
            donacion.setVerificadoPor("admin@kallpa.local");
        }
        return donacion;
    }

    private Campana crearCampana(String titulo, String descripcion, int metaDias, int porcentaje,
                                 String ubicacion, int beneficiarios, int meta) {
        Campana campana = new Campana();
        campana.setNombre(titulo);
        campana.setDescripcion(descripcion);
        campana.setMetaDias(metaDias);
        campana.setPorcentaje(porcentaje);
        campana.setUbicacion(ubicacion);
        campana.setBeneficiarios(beneficiarios);
        campana.setMeta(meta);
        return campana;
    }

    private Testimonio crearTestimonio(String nombre, String rol, String comentario) {
        Testimonio testimonio = new Testimonio();
        testimonio.setNombre(nombre);
        testimonio.setRol(rol);
        testimonio.setComentario(comentario);
        return testimonio;
    }

    private Donacion crearDonacion(String codigoLote, String nombreDonante, String producto, int cantidad, String estado, Campana campana) {
        Donacion donacion = new Donacion();
        donacion.setCodigoLote(codigoLote);
        donacion.setNombreDonante(nombreDonante);
        donacion.setProducto(producto);
        donacion.setCantidad(cantidad);
        donacion.setEstado(estado);
        donacion.setCampana(campana);
        return donacion;
    }

    private void crearRecepcion(Donacion donacion, Campana campana, RecepcionDonacionRepository recepcionDonacionRepository) {
        RecepcionDonacion recepcion = new RecepcionDonacion();
        recepcion.setDonacion(donacion);
        recepcion.setCampana(campana);
        recepcion.setEstado("CONFIRMADO");
        recepcion.setFechaRevision(java.time.LocalDateTime.now());
        recepcion.setRevisadoPor("Sistema");
        recepcionDonacionRepository.save(recepcion);
    }

}

