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
 * ResumenEspacio
 */

@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", date = "2026-10-19T19:10:40.663180100+02:00[Europe/Madrid]", comments = "Generator version: 7.26.0")
public class ResumenEspacio {

  private Float precio;

  private String dimensiones;

  public ResumenEspacio() {
    super();
  }

  /**
   * Constructor with only required parameters
   */
  public ResumenEspacio(Float precio, String dimensiones) {
    this.precio = precio;
    this.dimensiones = dimensiones;
  }

  public ResumenEspacio precio(Float precio) {
    this.precio = precio;
    return this;
  }

  /**
   * Precio del espacio alquilado.
   * minimum: 0
   * @return precio
   */
  @NotNull @DecimalMin(value = "0") 
  @Schema(name = "precio", description = "Precio del espacio alquilado.", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("precio")
  public Float getPrecio() {
    return precio;
  }

  @JsonProperty("precio")
  public void setPrecio(Float precio) {
    this.precio = precio;
  }

  public ResumenEspacio dimensiones(String dimensiones) {
    this.dimensiones = dimensiones;
    return this;
  }

  /**
   * Dimensiones del espacio alquilado.
   * @return dimensiones
   */
  @NotNull 
  @Schema(name = "dimensiones", description = "Dimensiones del espacio alquilado.", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("dimensiones")
  public String getDimensiones() {
    return dimensiones;
  }

  @JsonProperty("dimensiones")
  public void setDimensiones(String dimensiones) {
    this.dimensiones = dimensiones;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    ResumenEspacio resumenEspacio = (ResumenEspacio) o;
    return Objects.equals(this.precio, resumenEspacio.precio) &&
        Objects.equals(this.dimensiones, resumenEspacio.dimensiones);
  }

  @Override
  public int hashCode() {
    return Objects.hash(precio, dimensiones);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class ResumenEspacio {\n");
    sb.append("    precio: ").append(toIndentedString(precio)).append("\n");
    sb.append("    dimensiones: ").append(toIndentedString(dimensiones)).append("\n");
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

