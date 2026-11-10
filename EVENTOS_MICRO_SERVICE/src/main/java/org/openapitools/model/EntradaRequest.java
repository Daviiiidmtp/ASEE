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
 * EntradaRequest
 */

@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", date = "2026-10-19T19:06:02.975984800+02:00[Europe/Madrid]", comments = "Generator version: 7.26.0")
public class EntradaRequest {

  private Integer idFestival;

  private String evento;

  private String fecha;

  private String lugar;

  private String tipo;

  private Float precio;

  /**
   * Estado de la entrada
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

  private EstadoEnum estado = EstadoEnum.ACTIVA;

  private String compradorNombre;

  private String compradorEmail;

  private Boolean solicitudCancelacion = false;

  public EntradaRequest() {
    super();
  }

  /**
   * Constructor with only required parameters
   */
  public EntradaRequest(Integer idFestival, String evento, String fecha, String lugar, String tipo, Float precio, String compradorNombre, String compradorEmail) {
    this.idFestival = idFestival;
    this.evento = evento;
    this.fecha = fecha;
    this.lugar = lugar;
    this.tipo = tipo;
    this.precio = precio;
    this.compradorNombre = compradorNombre;
    this.compradorEmail = compradorEmail;
  }

  public EntradaRequest idFestival(Integer idFestival) {
    this.idFestival = idFestival;
    return this;
  }

  /**
   * ID del festival asociado
   * minimum: 1
   * @return idFestival
   */
  @NotNull @Min(value = 1) 
  @Schema(name = "id_festival", description = "ID del festival asociado", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("id_festival")
  public Integer getIdFestival() {
    return idFestival;
  }

  @JsonProperty("id_festival")
  public void setIdFestival(Integer idFestival) {
    this.idFestival = idFestival;
  }

  public EntradaRequest evento(String evento) {
    this.evento = evento;
    return this;
  }

  /**
   * Get evento
   * @return evento
   */
  @NotNull 
  @Schema(name = "evento", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("evento")
  public String getEvento() {
    return evento;
  }

  @JsonProperty("evento")
  public void setEvento(String evento) {
    this.evento = evento;
  }

  public EntradaRequest fecha(String fecha) {
    this.fecha = fecha;
    return this;
  }

  /**
   * Get fecha
   * @return fecha
   */
  @NotNull 
  @Schema(name = "fecha", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("fecha")
  public String getFecha() {
    return fecha;
  }

  @JsonProperty("fecha")
  public void setFecha(String fecha) {
    this.fecha = fecha;
  }

  public EntradaRequest lugar(String lugar) {
    this.lugar = lugar;
    return this;
  }

  /**
   * Get lugar
   * @return lugar
   */
  @NotNull 
  @Schema(name = "lugar", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("lugar")
  public String getLugar() {
    return lugar;
  }

  @JsonProperty("lugar")
  public void setLugar(String lugar) {
    this.lugar = lugar;
  }

  public EntradaRequest tipo(String tipo) {
    this.tipo = tipo;
    return this;
  }

  /**
   * Get tipo
   * @return tipo
   */
  @NotNull 
  @Schema(name = "tipo", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("tipo")
  public String getTipo() {
    return tipo;
  }

  @JsonProperty("tipo")
  public void setTipo(String tipo) {
    this.tipo = tipo;
  }

  public EntradaRequest precio(Float precio) {
    this.precio = precio;
    return this;
  }

  /**
   * Get precio
   * minimum: 0
   * @return precio
   */
  @NotNull @DecimalMin(value = "0") 
  @Schema(name = "precio", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("precio")
  public Float getPrecio() {
    return precio;
  }

  @JsonProperty("precio")
  public void setPrecio(Float precio) {
    this.precio = precio;
  }

  public EntradaRequest estado(EstadoEnum estado) {
    this.estado = estado;
    return this;
  }

  /**
   * Estado de la entrada
   * @return estado
   */
  
  @Schema(name = "estado", description = "Estado de la entrada", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("estado")
  public EstadoEnum getEstado() {
    return estado;
  }

  @JsonProperty("estado")
  public void setEstado(EstadoEnum estado) {
    this.estado = estado;
  }

  public EntradaRequest compradorNombre(String compradorNombre) {
    this.compradorNombre = compradorNombre;
    return this;
  }

  /**
   * Get compradorNombre
   * @return compradorNombre
   */
  @NotNull 
  @Schema(name = "comprador_nombre", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("comprador_nombre")
  public String getCompradorNombre() {
    return compradorNombre;
  }

  @JsonProperty("comprador_nombre")
  public void setCompradorNombre(String compradorNombre) {
    this.compradorNombre = compradorNombre;
  }

  public EntradaRequest compradorEmail(String compradorEmail) {
    this.compradorEmail = compradorEmail;
    return this;
  }

  /**
   * Get compradorEmail
   * @return compradorEmail
   */
  @NotNull @jakarta.validation.constraints.Email 
  @Schema(name = "comprador_email", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("comprador_email")
  public String getCompradorEmail() {
    return compradorEmail;
  }

  @JsonProperty("comprador_email")
  public void setCompradorEmail(String compradorEmail) {
    this.compradorEmail = compradorEmail;
  }

  public EntradaRequest solicitudCancelacion(Boolean solicitudCancelacion) {
    this.solicitudCancelacion = solicitudCancelacion;
    return this;
  }

  /**
   * Get solicitudCancelacion
   * @return solicitudCancelacion
   */
  
  @Schema(name = "solicitud_cancelacion", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("solicitud_cancelacion")
  public Boolean getSolicitudCancelacion() {
    return solicitudCancelacion;
  }

  @JsonProperty("solicitud_cancelacion")
  public void setSolicitudCancelacion(Boolean solicitudCancelacion) {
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
    EntradaRequest entradaRequest = (EntradaRequest) o;
    return Objects.equals(this.idFestival, entradaRequest.idFestival) &&
        Objects.equals(this.evento, entradaRequest.evento) &&
        Objects.equals(this.fecha, entradaRequest.fecha) &&
        Objects.equals(this.lugar, entradaRequest.lugar) &&
        Objects.equals(this.tipo, entradaRequest.tipo) &&
        Objects.equals(this.precio, entradaRequest.precio) &&
        Objects.equals(this.estado, entradaRequest.estado) &&
        Objects.equals(this.compradorNombre, entradaRequest.compradorNombre) &&
        Objects.equals(this.compradorEmail, entradaRequest.compradorEmail) &&
        Objects.equals(this.solicitudCancelacion, entradaRequest.solicitudCancelacion);
  }

  @Override
  public int hashCode() {
    return Objects.hash(idFestival, evento, fecha, lugar, tipo, precio, estado, compradorNombre, compradorEmail, solicitudCancelacion);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class EntradaRequest {\n");
    sb.append("    idFestival: ").append(toIndentedString(idFestival)).append("\n");
    sb.append("    evento: ").append(toIndentedString(evento)).append("\n");
    sb.append("    fecha: ").append(toIndentedString(fecha)).append("\n");
    sb.append("    lugar: ").append(toIndentedString(lugar)).append("\n");
    sb.append("    tipo: ").append(toIndentedString(tipo)).append("\n");
    sb.append("    precio: ").append(toIndentedString(precio)).append("\n");
    sb.append("    estado: ").append(toIndentedString(estado)).append("\n");
    sb.append("    compradorNombre: ").append(toIndentedString(compradorNombre)).append("\n");
    sb.append("    compradorEmail: ").append(toIndentedString(compradorEmail)).append("\n");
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

