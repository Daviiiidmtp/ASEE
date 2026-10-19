package org.openapitools.model;

import java.net.URI;
import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonTypeName;
import org.springframework.lang.Nullable;
import org.openapitools.jackson.nullable.JsonNullable;
import java.time.OffsetDateTime;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.media.Schema;


import java.util.*;
import jakarta.annotation.Generated;

/**
 * ObtenerProveedoresDelEvento200ResponseInner
 */

@JsonTypeName("obtener_proveedores_del_evento_200_response_inner")
@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", date = "2026-10-19T19:06:02.975984800+02:00[Europe/Madrid]", comments = "Generator version: 7.26.0")
public class ObtenerProveedoresDelEvento200ResponseInner {

  private @Nullable String proveedorNombre;

  private @Nullable String servicioTipo;

  private @Nullable String descripcion;

  private @Nullable String ubicacionParcela;

  public ObtenerProveedoresDelEvento200ResponseInner proveedorNombre(@Nullable String proveedorNombre) {
    this.proveedorNombre = proveedorNombre;
    return this;
  }

  /**
   * Get proveedorNombre
   * @return proveedorNombre
   */
  
  @Schema(name = "proveedor_nombre", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("proveedor_nombre")
  public @Nullable String getProveedorNombre() {
    return proveedorNombre;
  }

  @JsonProperty("proveedor_nombre")
  public void setProveedorNombre(@Nullable String proveedorNombre) {
    this.proveedorNombre = proveedorNombre;
  }

  public ObtenerProveedoresDelEvento200ResponseInner servicioTipo(@Nullable String servicioTipo) {
    this.servicioTipo = servicioTipo;
    return this;
  }

  /**
   * Get servicioTipo
   * @return servicioTipo
   */
  
  @Schema(name = "servicio_tipo", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("servicio_tipo")
  public @Nullable String getServicioTipo() {
    return servicioTipo;
  }

  @JsonProperty("servicio_tipo")
  public void setServicioTipo(@Nullable String servicioTipo) {
    this.servicioTipo = servicioTipo;
  }

  public ObtenerProveedoresDelEvento200ResponseInner descripcion(@Nullable String descripcion) {
    this.descripcion = descripcion;
    return this;
  }

  /**
   * Get descripcion
   * @return descripcion
   */
  
  @Schema(name = "descripcion", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("descripcion")
  public @Nullable String getDescripcion() {
    return descripcion;
  }

  @JsonProperty("descripcion")
  public void setDescripcion(@Nullable String descripcion) {
    this.descripcion = descripcion;
  }

  public ObtenerProveedoresDelEvento200ResponseInner ubicacionParcela(@Nullable String ubicacionParcela) {
    this.ubicacionParcela = ubicacionParcela;
    return this;
  }

  /**
   * Get ubicacionParcela
   * @return ubicacionParcela
   */
  
  @Schema(name = "ubicacion_parcela", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("ubicacion_parcela")
  public @Nullable String getUbicacionParcela() {
    return ubicacionParcela;
  }

  @JsonProperty("ubicacion_parcela")
  public void setUbicacionParcela(@Nullable String ubicacionParcela) {
    this.ubicacionParcela = ubicacionParcela;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    ObtenerProveedoresDelEvento200ResponseInner obtenerProveedoresDelEvento200ResponseInner = (ObtenerProveedoresDelEvento200ResponseInner) o;
    return Objects.equals(this.proveedorNombre, obtenerProveedoresDelEvento200ResponseInner.proveedorNombre) &&
        Objects.equals(this.servicioTipo, obtenerProveedoresDelEvento200ResponseInner.servicioTipo) &&
        Objects.equals(this.descripcion, obtenerProveedoresDelEvento200ResponseInner.descripcion) &&
        Objects.equals(this.ubicacionParcela, obtenerProveedoresDelEvento200ResponseInner.ubicacionParcela);
  }

  @Override
  public int hashCode() {
    return Objects.hash(proveedorNombre, servicioTipo, descripcion, ubicacionParcela);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class ObtenerProveedoresDelEvento200ResponseInner {\n");
    sb.append("    proveedorNombre: ").append(toIndentedString(proveedorNombre)).append("\n");
    sb.append("    servicioTipo: ").append(toIndentedString(servicioTipo)).append("\n");
    sb.append("    descripcion: ").append(toIndentedString(descripcion)).append("\n");
    sb.append("    ubicacionParcela: ").append(toIndentedString(ubicacionParcela)).append("\n");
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

