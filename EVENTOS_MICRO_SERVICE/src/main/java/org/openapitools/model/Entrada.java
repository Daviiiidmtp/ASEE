package org.openapitools.model;

import java.net.URI;
import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import org.springframework.lang.Nullable;
import org.openapitools.jackson.nullable.JsonNullable;
import java.time.OffsetDateTime;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.media.Schema;


import java.util.*;
import jakarta.annotation.Generated;

/**
 * Entrada
 */

@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", date = "2026-10-19T19:06:02.975984800+02:00[Europe/Madrid]", comments = "Generator version: 7.26.0")
public class Entrada {

  private String idEntrada;

  private Integer idFestival;

  private @Nullable String evento;

  private @Nullable String fecha;

  private @Nullable String lugar;

  private String tipo;

  private Float precio;

  /**
   * Gets or Sets estado
   */
  public enum EstadoEnum {
    ACTIVA("activa"),
    
    CANCELACION_SOLICITADA("cancelacion_solicitada"),
    
    CANCELADA("cancelada");

    private final String value;

    EstadoEnum(String value) {
      this.value = value;
    }

    @JsonValue
    public String getValue() {
      return value;
    }

    @Override
    public String toString() {
      return String.valueOf(value);
    }

    @JsonCreator
    public static EstadoEnum fromValue(String value) {
      for (EstadoEnum b : EstadoEnum.values()) {
        if (b.value.equals(value)) {
          return b;
        }
      }
      throw new IllegalArgumentException("Unexpected value '" + value + "'");
    }
  }

  private EstadoEnum estado;

  private @Nullable String compradorNombre;

  private String compradorEmail;

  private @Nullable String codigoQr;

  private @Nullable Boolean solicitudCancelacion;

  public Entrada() {
    super();
  }

  /**
   * Constructor with only required parameters
   */
  public Entrada(String idEntrada, Integer idFestival, String tipo, Float precio, EstadoEnum estado, String compradorEmail) {
    this.idEntrada = idEntrada;
    this.idFestival = idFestival;
    this.tipo = tipo;
    this.precio = precio;
    this.estado = estado;
    this.compradorEmail = compradorEmail;
  }

  public Entrada idEntrada(String idEntrada) {
    this.idEntrada = idEntrada;
    return this;
  }

  /**
   * Get idEntrada
   * @return idEntrada
   */
  @NotNull 
  @Schema(name = "id_entrada", example = "entrada-test-001", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("id_entrada")
  public String getIdEntrada() {
    return idEntrada;
  }

  @JsonProperty("id_entrada")
  public void setIdEntrada(String idEntrada) {
    this.idEntrada = idEntrada;
  }

  public Entrada idFestival(Integer idFestival) {
    this.idFestival = idFestival;
    return this;
  }

  /**
   * Get idFestival
   * minimum: 1
   * @return idFestival
   */
  @NotNull @Min(value = 1) 
  @Schema(name = "id_festival", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("id_festival")
  public Integer getIdFestival() {
    return idFestival;
  }

  @JsonProperty("id_festival")
  public void setIdFestival(Integer idFestival) {
    this.idFestival = idFestival;
  }

  public Entrada evento(@Nullable String evento) {
    this.evento = evento;
    return this;
  }

  /**
   * Get evento
   * @return evento
   */
  
  @Schema(name = "evento", example = "Subsonic Belgium", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("evento")
  public @Nullable String getEvento() {
    return evento;
  }

  @JsonProperty("evento")
  public void setEvento(@Nullable String evento) {
    this.evento = evento;
  }

  public Entrada fecha(@Nullable String fecha) {
    this.fecha = fecha;
    return this;
  }

  /**
   * Get fecha
   * @return fecha
   */
  
  @Schema(name = "fecha", example = "18 – 27 Julio 2026", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("fecha")
  public @Nullable String getFecha() {
    return fecha;
  }

  @JsonProperty("fecha")
  public void setFecha(@Nullable String fecha) {
    this.fecha = fecha;
  }

  public Entrada lugar(@Nullable String lugar) {
    this.lugar = lugar;
    return this;
  }

  /**
   * Get lugar
   * @return lugar
   */
  
  @Schema(name = "lugar", example = "Dreamville Grounds, Boom", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("lugar")
  public @Nullable String getLugar() {
    return lugar;
  }

  @JsonProperty("lugar")
  public void setLugar(@Nullable String lugar) {
    this.lugar = lugar;
  }

  public Entrada tipo(String tipo) {
    this.tipo = tipo;
    return this;
  }

  /**
   * Get tipo
   * @return tipo
   */
  @NotNull 
  @Schema(name = "tipo", example = "Weekend Pass", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("tipo")
  public String getTipo() {
    return tipo;
  }

  @JsonProperty("tipo")
  public void setTipo(String tipo) {
    this.tipo = tipo;
  }

  public Entrada precio(Float precio) {
    this.precio = precio;
    return this;
  }

  /**
   * Get precio
   * minimum: 0
   * @return precio
   */
  @NotNull @DecimalMin(value = "0") 
  @Schema(name = "precio", example = "199.0", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("precio")
  public Float getPrecio() {
    return precio;
  }

  @JsonProperty("precio")
  public void setPrecio(Float precio) {
    this.precio = precio;
  }

  public Entrada estado(EstadoEnum estado) {
    this.estado = estado;
    return this;
  }

  /**
   * Get estado
   * @return estado
   */
  @NotNull 
  @Schema(name = "estado", example = "activa", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("estado")
  public EstadoEnum getEstado() {
    return estado;
  }

  @JsonProperty("estado")
  public void setEstado(EstadoEnum estado) {
    this.estado = estado;
  }

  public Entrada compradorNombre(@Nullable String compradorNombre) {
    this.compradorNombre = compradorNombre;
    return this;
  }

  /**
   * Get compradorNombre
   * @return compradorNombre
   */
  
  @Schema(name = "comprador_nombre", example = "David García López", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("comprador_nombre")
  public @Nullable String getCompradorNombre() {
    return compradorNombre;
  }

  @JsonProperty("comprador_nombre")
  public void setCompradorNombre(@Nullable String compradorNombre) {
    this.compradorNombre = compradorNombre;
  }

  public Entrada compradorEmail(String compradorEmail) {
    this.compradorEmail = compradorEmail;
    return this;
  }

  /**
   * Get compradorEmail
   * @return compradorEmail
   */
  @NotNull @jakarta.validation.constraints.Email 
  @Schema(name = "comprador_email", example = "cliente@subsonic.com", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("comprador_email")
  public String getCompradorEmail() {
    return compradorEmail;
  }

  @JsonProperty("comprador_email")
  public void setCompradorEmail(String compradorEmail) {
    this.compradorEmail = compradorEmail;
  }

  public Entrada codigoQr(@Nullable String codigoQr) {
    this.codigoQr = codigoQr;
    return this;
  }

  /**
   * Get codigoQr
   * @return codigoQr
   */
  
  @Schema(name = "codigo_qr", example = "QR-BE2026-001", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("codigo_qr")
  public @Nullable String getCodigoQr() {
    return codigoQr;
  }

  @JsonProperty("codigo_qr")
  public void setCodigoQr(@Nullable String codigoQr) {
    this.codigoQr = codigoQr;
  }

  public Entrada solicitudCancelacion(@Nullable Boolean solicitudCancelacion) {
    this.solicitudCancelacion = solicitudCancelacion;
    return this;
  }

  /**
   * Get solicitudCancelacion
   * @return solicitudCancelacion
   */
  
  @Schema(name = "solicitud_cancelacion", example = "false", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("solicitud_cancelacion")
  public @Nullable Boolean getSolicitudCancelacion() {
    return solicitudCancelacion;
  }

  @JsonProperty("solicitud_cancelacion")
  public void setSolicitudCancelacion(@Nullable Boolean solicitudCancelacion) {
    this.solicitudCancelacion = solicitudCancelacion;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    Entrada entrada = (Entrada) o;
    return Objects.equals(this.idEntrada, entrada.idEntrada) &&
        Objects.equals(this.idFestival, entrada.idFestival) &&
        Objects.equals(this.evento, entrada.evento) &&
        Objects.equals(this.fecha, entrada.fecha) &&
        Objects.equals(this.lugar, entrada.lugar) &&
        Objects.equals(this.tipo, entrada.tipo) &&
        Objects.equals(this.precio, entrada.precio) &&
        Objects.equals(this.estado, entrada.estado) &&
        Objects.equals(this.compradorNombre, entrada.compradorNombre) &&
        Objects.equals(this.compradorEmail, entrada.compradorEmail) &&
        Objects.equals(this.codigoQr, entrada.codigoQr) &&
        Objects.equals(this.solicitudCancelacion, entrada.solicitudCancelacion);
  }

  @Override
  public int hashCode() {
    return Objects.hash(idEntrada, idFestival, evento, fecha, lugar, tipo, precio, estado, compradorNombre, compradorEmail, codigoQr, solicitudCancelacion);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class Entrada {\n");
    sb.append("    idEntrada: ").append(toIndentedString(idEntrada)).append("\n");
    sb.append("    idFestival: ").append(toIndentedString(idFestival)).append("\n");
    sb.append("    evento: ").append(toIndentedString(evento)).append("\n");
    sb.append("    fecha: ").append(toIndentedString(fecha)).append("\n");
    sb.append("    lugar: ").append(toIndentedString(lugar)).append("\n");
    sb.append("    tipo: ").append(toIndentedString(tipo)).append("\n");
    sb.append("    precio: ").append(toIndentedString(precio)).append("\n");
    sb.append("    estado: ").append(toIndentedString(estado)).append("\n");
    sb.append("    compradorNombre: ").append(toIndentedString(compradorNombre)).append("\n");
    sb.append("    compradorEmail: ").append(toIndentedString(compradorEmail)).append("\n");
    sb.append("    codigoQr: ").append(toIndentedString(codigoQr)).append("\n");
    sb.append("    solicitudCancelacion: ").append(toIndentedString(solicitudCancelacion)).append("\n");
    sb.append("}");
    return sb.toString();
  }

  /**
   * Convert the given object to string with each line indented by 4 spaces
   * (except the first line).
   */
  private String toIndentedString(@Nullable Object o) {
    return o == null ? "null" : o.toString().replace("\n", "\n    ");
  }
}

