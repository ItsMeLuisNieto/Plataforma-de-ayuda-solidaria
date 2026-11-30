package pe.utp.proyectofinal.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@JsonIgnoreProperties(ignoreUnknown = true)
public class DonacionMonetariaRequest {

    @NotBlank(message = "El nombre del donante es obligatorio")
    @Size(max = 150, message = "El nombre no puede superar los 150 caracteres")
    @JsonAlias({"nombre", "donante", "nombre_donante"})
    private String nombreDonante;

    @NotNull(message = "El monto es obligatorio")
    @DecimalMin(value = "0.01", message = "El monto debe ser mayor a 0")
    @Digits(integer = 8, fraction = 2, message = "El monto debe tener hasta 2 decimales")
    @JsonAlias({"monto", "amount"})
    private BigDecimal monto;

    @NotBlank(message = "El código de operación es obligatorio")
    @Pattern(regexp = "^[0-9]{3,10}$", message = "El código de operación debe tener entre 3 y 10 dígitos")
    @JsonAlias({"codigo", "codigo_operacion", "operacion"})
    private String codigoOperacion;

    @NotBlank(message = "El método de pago es obligatorio")
    @Pattern(regexp = "(?i)^(YAPE|PLIN)$", message = "El método de pago debe ser YAPE o PLIN")
    @JsonAlias({"metodo", "metodo_pago", "proveedor"})
    private String metodoPago;

    @NotNull(message = "La campaña destino es obligatoria")
    @JsonAlias({"campana_id", "idCampana", "id_campana"})
    private Long campanaId;

    @PastOrPresent(message = "La fecha del pago no puede ser futura")
    @JsonAlias({"fecha", "fecha_pago"})
    private LocalDate fechaDonacion;

    public DonacionMonetariaRequest() {}

    public String getNombreDonante() { return nombreDonante; }
    public void setNombreDonante(String nombreDonante) { this.nombreDonante = nombreDonante; }

    public BigDecimal getMonto() { return monto; }
    public void setMonto(BigDecimal monto) { this.monto = monto; }

    public String getCodigoOperacion() { return codigoOperacion; }
    public void setCodigoOperacion(String codigoOperacion) { this.codigoOperacion = codigoOperacion; }

    public String getMetodoPago() { return metodoPago; }
    public void setMetodoPago(String metodoPago) { this.metodoPago = metodoPago; }

    public Long getCampanaId() { return campanaId; }
    public void setCampanaId(Long campanaId) { this.campanaId = campanaId; }

    public LocalDate getFechaDonacion() { return fechaDonacion; }
    public void setFechaDonacion(LocalDate fechaDonacion) { this.fechaDonacion = fechaDonacion; }
}
