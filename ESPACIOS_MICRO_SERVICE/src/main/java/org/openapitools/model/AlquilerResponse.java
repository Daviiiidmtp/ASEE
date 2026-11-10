package org.openapitools.model;

import java.net.URI;
import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import java.time.OffsetDateTime;
import java.util.Arrays;
import org.openapitools.jackson.nullable.JsonNullable;
import org.openapitools.model.ResumenEspacio;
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
 * AlquilerResponse
 */

@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", date = "2026-10-19T19:10:40.663180100+02:00[Europe/Madrid]", comments = "Generator version: 7.26.0")
public class AlquilerResponse {

  private Integer idAlquiler;

  private String proveedorId;

  private Integer eventoId;

  private @Nullable String negocio;

  private @Nullable String contacto;

  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
  private OffsetDateTime fechaIni;

  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
  private OffsetDateTime fechaFin;

  private JsonNullable<String> comentarios = JsonNullable.<String>undefined();

  /**
   * Gets or Sets estado
   */
  public enum EstadoEnum {
    PENDIENTE("pendiente"),
    
    CONFIRMADO("confirmado"),
    
    CANCELADO("cancelado"),
    
    FINALIZADO("finalizado");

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

  private ResumenEspacio resumenEspacio;

  public AlquilerResponse() {
    super();
  }

  /**
   * Constructor with only required parameters
   */
  public AlquilerResponse(Integer idAlquiler, String proveedorId, Integer eventoId, OffsetDateTime fechaIni, OffsetDateTime fechaFin, EstadoEnum estado, ResumenEspacio resumenEspacio) {
    this.idAlquiler = idAlquiler;
    this.proveedorId = proveedorId;
    this.eventoId = eventoId;
    this.fechaIni = fechaIni;
    this.fechaFin = fechaFin;
    this.estado = estado;
    this.resumenEspacio = resumenEspacio;
  }

  public AlquilerResponse idAlquiler(Integer idAlquiler) {
    this.idAlquiler = idAlquiler;
    return this;
  }

  /**
   * Get idAlquiler
   * @return idAlquiler
   */
  
  @Schema(name = "id_alquiler", accessMode = Schema.AccessMode.READ_ONLY, requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("id_alquiler")
  public Integer getIdAlquiler() {
    return idAlquiler;
  }

  @JsonProperty("id_alquiler")
  public void setIdAlquiler(Integer idAlquiler) {
    this.idAlquiler = idAlquiler;
  }

  public AlquilerResponse proveedorId(String proveedorId) {
    this.proveedorId = proveedorId;
    return this;
  }

  /**
   * Identificador o correo del proveedor.
   * @return proveedorId
   */
  @NotNull 
  @Schema(name = "proveedor_id", description = "Identificador o correo del proveedor.", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("proveedor_id")
  public String getProveedorId() {
    return proveedorId;
  }

  @JsonProperty("proveedor_id")
  public void setProveedorId(String proveedorId) {
    this.proveedorId = proveedorId;
  }

  public AlquilerResponse eventoId(Integer eventoId) {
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

  public AlquilerResponse negocio(@Nullable String negocio) {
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

  public AlquilerResponse contacto(@Nullable String contacto) {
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

  public AlquilerResponse fechaIni(OffsetDateTime fechaIni) {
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

  public AlquilerResponse fechaFin(OffsetDateTime fechaFin) {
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

  public AlquilerResponse comentarios(String comentarios) {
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

  public AlquilerResponse estado(EstadoEnum estado) {
    this.estado = estado;
    return this;
  }

  /**
   * Get estado
   * @return estado
   */
  @NotNull 
  @Schema(name = "estado", example = "pendiente", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("estado")
  public EstadoEnum getEstado() {
    return estado;
  }

  @JsonProperty("estado")
  public void setEstado(EstadoEnum estado) {
    this.estado = estado;
  }

  public AlquilerResponse resumenEspacio(ResumenEspacio resumenEspacio) {
    this.resumenEspacio = resumenEspacio;
    return this;
  }

  /**
   * Get resumenEspacio
   * @return resumenEspacio
   */
  @NotNull @Valid 
  @Schema(name = "resumenEspacio", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("resumenEspacio")
  public ResumenEspacio getResumenEspacio() {
    return resumenEspacio;
  }

  @JsonProperty("resumenEspacio")
  public void setResumenEspacio(ResumenEspacio resumenEspacio) {
    this.resumenEspacio = resumenEspacio;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    AlquilerResponse alquilerResponse = (AlquilerResponse) o;
    return Objects.equals(this.idAlquiler, alquilerResponse.idAlquiler) &&
        Objects.equals(this.proveedorId, alquilerResponse.proveedorId) &&
        Objects.equals(this.eventoId, alquilerResponse.eventoId) &&
        Objects.equals(this.negocio, alquilerResponse.negocio) &&
        Objects.equals(this.contacto, alquilerResponse.contacto) &&
        Objects.equals(this.fechaIni, alquilerResponse.fechaIni) &&
        Objects.equals(this.fechaFin, alquilerResponse.fechaFin) &&
        equalsNullable(this.comentarios, alquilerResponse.comentarios) &&
        Objects.equals(this.estado, alquilerResponse.estado) &&
        Objects.equals(this.resumenEspacio, alquilerResponse.resumenEspacio);
  }

  private static <T> boolean equalsNullable(JsonNullable<T> a, JsonNullable<T> b) {
    return a == b || (a != null && b != null && a.isPresent() && b.isPresent() && Objects.deepEquals(a.get(), b.get()));
  }

  @Override
  public int hashCode() {
    return Objects.hash(idAlquiler, proveedorId, eventoId, negocio, contacto, fechaIni, fechaFin, hashCodeNullable(comentarios), estado, resumenEspacio);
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
    sb.append("class AlquilerResponse {\n");
    sb.append("    idAlquiler: ").append(toIndentedString(idAlquiler)).append("\n");
    sb.append("    proveedorId: ").append(toIndentedString(proveedorId)).append("\n");
    sb.append("    eventoId: ").append(toIndentedString(eventoId)).append("\n");
    sb.append("    negocio: ").append(toIndentedString(negocio)).append("\n");
    sb.append("    contacto: ").append(toIndentedString(contacto)).append("\n");
    sb.append("    fechaIni: ").append(toIndentedString(fechaIni)).append("\n");
    sb.append("    fechaFin: ").append(toIndentedString(fechaFin)).append("\n");
    sb.append("    comentarios: ").append(toIndentedString(comentarios)).append("\n");
    sb.append("    estado: ").append(toIndentedString(estado)).append("\n");
    sb.append("    resumenEspacio: ").append(toIndentedString(resumenEspacio)).append("\n");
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

