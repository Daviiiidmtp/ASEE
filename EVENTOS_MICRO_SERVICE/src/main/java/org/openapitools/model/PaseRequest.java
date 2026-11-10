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
 * PaseRequest
 */

@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", date = "2026-10-19T19:06:02.975984800+02:00[Europe/Madrid]", comments = "Generator version: 7.26.0")
public class PaseRequest {

  private String nombre;

  private Float precio;

  public PaseRequest() {
    super();
  }

  /**
   * Constructor with only required parameters
   */
  public PaseRequest(String nombre, Float precio) {
    this.nombre = nombre;
    this.precio = precio;
  }

  public PaseRequest nombre(String nombre) {
    this.nombre = nombre;
    return this;
  }

  /**
   * Get nombre
   * @return nombre
   */
  @NotNull @Size(min = 1) 
  @Schema(name = "nombre", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("nombre")
  public String getNombre() {
    return nombre;
  }

  @JsonProperty("nombre")
  public void setNombre(String nombre) {
    this.nombre = nombre;
  }

  public PaseRequest precio(Float precio) {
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

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    PaseRequest paseRequest = (PaseRequest) o;
    return Objects.equals(this.nombre, paseRequest.nombre) &&
        Objects.equals(this.precio, paseRequest.precio);
  }

  @Override
  public int hashCode() {
    return Objects.hash(nombre, precio);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class PaseRequest {\n");
    sb.append("    nombre: ").append(toIndentedString(nombre)).append("\n");
    sb.append("    precio: ").append(toIndentedString(precio)).append("\n");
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

