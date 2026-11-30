package pe.utp.proyectofinal.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

/**
 * Donación de dinero recibida mediante un QR (Yape o Plin).
 * Se separa de {@link Donacion} porque el progreso financiero se calcula con
 * montos en soles y con un estado de verificación distinto al de las especies.
 */
@Entity
@Table(name = "donaciones_monetarias")
public class DonacionMonetaria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String nombreDonante;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal monto;

    @Column(nullable = false, length = 20)
    private String codigoOperacion;

    @Column(nullable = false, length = 10)
    private String metodoPago;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "campana_id", nullable = false)
    @JsonIgnoreProperties({"donaciones", "hibernateLazyInitializer", "handler"})
    private Campana campana;

    @Column(nullable = false)
    private LocalDate fechaDonacion;

    @Column(nullable = false)
    private LocalDateTime fechaRegistro;

    @Column(nullable = false, length = 20)
    private String estado;

    private LocalDateTime fechaVerificacion;

    @Column(length = 100)
    private String verificadoPor;

    @Column(length = 255)
    private String referenciaExterna;

    @PrePersist
    public void prePersist() {
        if (this.fechaRegistro == null) {
            this.fechaRegistro = LocalDateTime.now();
        }
        if (this.fechaDonacion == null) {
            this.fechaDonacion = LocalDate.now();
        }
        if (this.estado == null || this.estado.isBlank()) {
            this.estado = "REGISTRADO";
        }
        if (this.metodoPago != null) {
            this.metodoPago = this.metodoPago.trim().toUpperCase();
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombreDonante() { return nombreDonante; }
    public void setNombreDonante(String nombreDonante) { this.nombreDonante = nombreDonante; }

    public BigDecimal getMonto() { return monto; }
    public void setMonto(BigDecimal monto) { this.monto = monto; }

    public String getCodigoOperacion() { return codigoOperacion; }
    public void setCodigoOperacion(String codigoOperacion) { this.codigoOperacion = codigoOperacion; }

    public String getMetodoPago() { return metodoPago; }
    public void setMetodoPago(String metodoPago) { this.metodoPago = metodoPago; }

    public Campana getCampana() { return campana; }
    public void setCampana(Campana campana) { this.campana = campana; }

    public LocalDate getFechaDonacion() { return fechaDonacion; }
    public void setFechaDonacion(LocalDate fechaDonacion) { this.fechaDonacion = fechaDonacion; }

    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(LocalDateTime fechaRegistro) { this.fechaRegistro = fechaRegistro; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public LocalDateTime getFechaVerificacion() { return fechaVerificacion; }
    public void setFechaVerificacion(LocalDateTime fechaVerificacion) { this.fechaVerificacion = fechaVerificacion; }

    public String getVerificadoPor() { return verificadoPor; }
    public void setVerificadoPor(String verificadoPor) { this.verificadoPor = verificadoPor; }

    public String getReferenciaExterna() { return referenciaExterna; }
    public void setReferenciaExterna(String referenciaExterna) { this.referenciaExterna = referenciaExterna; }

    public Long getCampanaId() {
        return campana != null ? campana.getId() : null;
    }

    public String getCampanaTitulo() {
        if (campana == null) {
            return null;
        }
        return campana.getNombre() != null ? campana.getNombre() : campana.getTitulo();
    }
}
