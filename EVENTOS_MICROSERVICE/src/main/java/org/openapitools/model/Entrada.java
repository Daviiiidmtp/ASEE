package org.openapitools.model;

import java.net.URI;
import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonCreator;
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

  private @Nullable String idEntrada;

  private @Nullable String idFestival;

  private @Nullable String evento;

  private @Nullable String fecha;

  private @Nullable String lugar;

  private @Nullable String tipo;

  private @Nullable Float precio;

  private @Nullable String estado;

  private @Nullable String compradorNombre;

  private @Nullable String compradorEmail;

  private @Nullable String codigoQr;

  private @Nullable Boolean solicitudCancelacion;

  public Entrada idEntrada(@Nullable String idEntrada) {
    this.idEntrada = idEntrada;
    return this;
  }

  /**
   * Get idEntrada
   * @return idEntrada
   */
  
  @Schema(name = "id_entrada", example = "entrada-test-001", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("id_entrada")
  public @Nullable String getIdEntrada() {
    return idEntrada;
  }

  @JsonProperty("id_entrada")
  public void setIdEntrada(@Nullable String idEntrada) {
    this.idEntrada = idEntrada;
  }

  public Entrada idFestival(@Nullable String idFestival) {
    this.idFestival = idFestival;
    return this;
  }

  /**
   * Get idFestival
   * @return idFestival
   */
  
  @Schema(name = "id_festival", example = "evento-belgium", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("id_festival")
  public @Nullable String getIdFestival() {
    return idFestival;
  }

  @JsonProperty("id_festival")
  public void setIdFestival(@Nullable String idFestival) {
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

  public Entrada tipo(@Nullable String tipo) {
    this.tipo = tipo;
    return this;
  }

  /**
   * Get tipo
   * @return tipo
   */
  
  @Schema(name = "tipo", example = "Weekend Pass", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("tipo")
  public @Nullable String getTipo() {
    return tipo;
  }

  @JsonProperty("tipo")
  public void setTipo(@Nullable String tipo) {
    this.tipo = tipo;
  }

  public Entrada precio(@Nullable Float precio) {
    this.precio = precio;
    return this;
  }

  /**
   * Get precio
   * @return precio
   */
  
  @Schema(name = "precio", example = "199.0", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("precio")
  public @Nullable Float getPrecio() {
    return precio;
  }

  @JsonProperty("precio")
  public void setPrecio(@Nullable Float precio) {
    this.precio = precio;
  }

  public Entrada estado(@Nullable String estado) {
    this.estado = estado;
    return this;
  }

  /**
   * Get estado
   * @return estado
   */
  
  @Schema(name = "estado", example = "activa", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("estado")
  public @Nullable String getEstado() {
    return estado;
  }

  @JsonProperty("estado")
  public void setEstado(@Nullable String estado) {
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

  public Entrada compradorEmail(@Nullable String compradorEmail) {
    this.compradorEmail = compradorEmail;
    return this;
  }

  /**
   * Get compradorEmail
   * @return compradorEmail
   */
  @jakarta.validation.constraints.Email 
  @Schema(name = "comprador_email", example = "cliente@subsonic.com", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("comprador_email")
  public @Nullable String getCompradorEmail() {
    return compradorEmail;
  }

  @JsonProperty("comprador_email")
  public void setCompradorEmail(@Nullable String compradorEmail) {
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

