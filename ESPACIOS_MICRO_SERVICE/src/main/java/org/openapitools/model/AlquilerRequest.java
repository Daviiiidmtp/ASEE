package org.openapitools.model;

import java.net.URI;
import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonCreator;
import java.time.OffsetDateTime;
import java.util.Arrays;
import org.openapitools.jackson.nullable.JsonNullable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.lang.Nullable;
import java.util.NoSuchElementException;
import org.openapitools.jackson.nullable.JsonNullable;
import java.time.OffsetDateTime;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.media.Schema;


import java.util.*;
import jakarta.annotation.Generated;

/**
 * AlquilerRequest
 */

@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", date = "2026-10-19T19:10:40.663180100+02:00[Europe/Madrid]", comments = "Generator version: 7.26.0")
public class AlquilerRequest {

  private String proveedorId;

  private Integer eventoId;

  private @Nullable String negocio;

  private @Nullable String contacto;

  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
  private OffsetDateTime fechaIni;

  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
  private OffsetDateTime fechaFin;

  private JsonNullable<String> comentarios = JsonNullable.<String>undefined();

  public AlquilerRequest() {
    super();
  }

  /**
   * Constructor with only required parameters
   */
  public AlquilerRequest(String proveedorId, Integer eventoId, OffsetDateTime fechaIni, OffsetDateTime fechaFin) {
    this.proveedorId = proveedorId;
    this.eventoId = eventoId;
    this.fechaIni = fechaIni;
    this.fechaFin = fechaFin;
  }

  public AlquilerRequest proveedorId(String proveedorId) {
    this.proveedorId = proveedorId;
    return this;
  }

  /**
   * Get proveedorId
   * @return proveedorId
   */
  @NotNull 
  @Schema(name = "proveedor_id", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("proveedor_id")
  public String getProveedorId() {
    return proveedorId;
  }

  @JsonProperty("proveedor_id")
  public void setProveedorId(String proveedorId) {
    this.proveedorId = proveedorId;
  }

  public AlquilerRequest eventoId(Integer eventoId) {
    this.eventoId = eventoId;
    return this;
  }

  /**
   * Festival del alquiler (id_festival del microservicio de Eventos).
   * minimum: 1
   * @return eventoId
   */
  @NotNull @Min(value = 1) 
  @Schema(name = "evento_id", description = "Festival del alquiler (id_festival del microservicio de Eventos).", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("evento_id")
  public Integer getEventoId() {
    return eventoId;
  }

  @JsonProperty("evento_id")
  public void setEventoId(Integer eventoId) {
    this.eventoId = eventoId;
  }

  public AlquilerRequest negocio(@Nullable String negocio) {
    this.negocio = negocio;
    return this;
  }

  /**
   * Get negocio
   * @return negocio
   */
  
  @Schema(name = "negocio", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("negocio")
  public @Nullable String getNegocio() {
    return negocio;
  }

  @JsonProperty("negocio")
  public void setNegocio(@Nullable String negocio) {
    this.negocio = negocio;
  }

  public AlquilerRequest contacto(@Nullable String contacto) {
    this.contacto = contacto;
    return this;
  }

  /**
   * Get contacto
   * @return contacto
   */
  
  @Schema(name = "contacto", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("contacto")
  public @Nullable String getContacto() {
    return contacto;
  }

  @JsonProperty("contacto")
  public void setContacto(@Nullable String contacto) {
    this.contacto = contacto;
  }

  public AlquilerRequest fechaIni(OffsetDateTime fechaIni) {
    this.fechaIni = fechaIni;
    return this;
  }

  /**
   * Get fechaIni
   * @return fechaIni
   */
  @NotNull @Valid 
  @Schema(name = "fecha_ini", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("fecha_ini")
  public OffsetDateTime getFechaIni() {
    return fechaIni;
  }

  @JsonProperty("fecha_ini")
  public void setFechaIni(OffsetDateTime fechaIni) {
    this.fechaIni = fechaIni;
  }

  public AlquilerRequest fechaFin(OffsetDateTime fechaFin) {
    this.fechaFin = fechaFin;
    return this;
  }

  /**
   * Get fechaFin
   * @return fechaFin
   */
  @NotNull @Valid 
  @Schema(name = "fecha_fin", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("fecha_fin")
  public OffsetDateTime getFechaFin() {
    return fechaFin;
  }

  @JsonProperty("fecha_fin")
  public void setFechaFin(OffsetDateTime fechaFin) {
    this.fechaFin = fechaFin;
  }

  public AlquilerRequest comentarios(String comentarios) {
    this.comentarios = JsonNullable.of(comentarios);
    return this;
  }

  /**
   * Get comentarios
   * @return comentarios
   */
  
  @Schema(name = "comentarios", requiredMode = Schema.RequiredMode.NOT_REQUIRED, nullable = true)
  @JsonProperty("comentarios")
  public JsonNullable<String> getComentarios() {
    return comentarios;
  }

  public void setComentarios(JsonNullable<String> comentarios) {
    this.comentarios = comentarios;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    AlquilerRequest alquilerRequest = (AlquilerRequest) o;
    return Objects.equals(this.proveedorId, alquilerRequest.proveedorId) &&
        Objects.equals(this.eventoId, alquilerRequest.eventoId) &&
        Objects.equals(this.negocio, alquilerRequest.negocio) &&
        Objects.equals(this.contacto, alquilerRequest.contacto) &&
        Objects.equals(this.fechaIni, alquilerRequest.fechaIni) &&
        Objects.equals(this.fechaFin, alquilerRequest.fechaFin) &&
        equalsNullable(this.comentarios, alquilerRequest.comentarios);
  }

  private static <T> boolean equalsNullable(JsonNullable<T> a, JsonNullable<T> b) {
    return a == b || (a != null && b != null && a.isPresent() && b.isPresent() && Objects.deepEquals(a.get(), b.get()));
  }

  @Override
  public int hashCode() {
    return Objects.hash(proveedorId, eventoId, negocio, contacto, fechaIni, fechaFin, hashCodeNullable(comentarios));
  }

  private static <T> int hashCodeNullable(JsonNullable<T> a) {
    if (a == null) {
      return 1;
    }
    return a.isPresent() ? Arrays.deepHashCode(new Object[]{a.get()}) : 31;
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class AlquilerRequest {\n");
    sb.append("    proveedorId: ").append(toIndentedString(proveedorId)).append("\n");
    sb.append("    eventoId: ").append(toIndentedString(eventoId)).append("\n");
    sb.append("    negocio: ").append(toIndentedString(negocio)).append("\n");
    sb.append("    contacto: ").append(toIndentedString(contacto)).append("\n");
    sb.append("    fechaIni: ").append(toIndentedString(fechaIni)).append("\n");
    sb.append("    fechaFin: ").append(toIndentedString(fechaFin)).append("\n");
    sb.append("    comentarios: ").append(toIndentedString(comentarios)).append("\n");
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

