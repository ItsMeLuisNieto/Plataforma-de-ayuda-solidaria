package pe.utp.proyectofinal.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

@Entity
@Table(name = "campanas")
public class Campana {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "titulo", nullable = false, length = 150)
    private String nombre;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String descripcion;

    @Column(nullable = false)
    private int metaDias;

    @Column(nullable = false)
    private int porcentaje;

    @Column(nullable = false, length = 100)
    private String ubicacion;

    @Column(nullable = false)
    private int beneficiarios;

    @Column(nullable = false)
    private int meta;

    /** Valor calculado; no se persiste. Se envía al frontend junto al porcentaje. */
    @Transient
    private BigDecimal recaudado = BigDecimal.ZERO;

    @Column(nullable = false)
    private LocalDateTime fechaCreacion;

    @JsonIgnore
    @OneToMany(mappedBy = "campana", cascade = CascadeType.ALL)
    private List<Donacion> donaciones = new ArrayList<>();

    @PrePersist
    public void prePersist() {
        this.fechaCreacion = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getTitulo() { return nombre; }
    public void setTitulo(String titulo) { this.nombre = titulo; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public int getMetaDias() { return metaDias; }
    public void setMetaDias(int metaDias) { this.metaDias = metaDias; }
    public int getPorcentaje() { return porcentaje; }
    public void setPorcentaje(int porcentaje) { this.porcentaje = porcentaje; }
    public String getUbicacion() { return ubicacion; }
    public void setUbicacion(String ubicacion) { this.ubicacion = ubicacion; }
    public int getBeneficiarios() { return beneficiarios; }
    public void setBeneficiarios(int beneficiarios) { this.beneficiarios = beneficiarios; }
    public int getMeta() { return meta; }
    public void setMeta(int meta) { this.meta = meta; }
    public BigDecimal getRecaudado() { return recaudado; }
    public void setRecaudado(BigDecimal recaudado) { this.recaudado = recaudado; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }
    public List<Donacion> getDonaciones() { return donaciones; }
    public void setDonaciones(List<Donacion> donaciones) { this.donaciones = donaciones; }
}
