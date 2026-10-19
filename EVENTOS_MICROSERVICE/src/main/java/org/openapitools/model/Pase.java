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
 * Pase
 */

@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", date = "2026-10-19T19:06:02.975984800+02:00[Europe/Madrid]", comments = "Generator version: 7.26.0")
public class Pase {

  private @Nullable Integer idPase;

  private @Nullable String nombre;

  private @Nullable Float precio;

  public Pase idPase(@Nullable Integer idPase) {
    this.idPase = idPase;
    return this;
  }

  /**
   * Get idPase
   * @return idPase
   */
  
  @Schema(name = "id_pase", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("id_pase")
  public @Nullable Integer getIdPase() {
    return idPase;
  }

  @JsonProperty("id_pase")
  public void setIdPase(@Nullable Integer idPase) {
    this.idPase = idPase;
  }

  public Pase nombre(@Nullable String nombre) {
    this.nombre = nombre;
    return this;
  }

  /**
   * Get nombre
   * @return nombre
   */
  
  @Schema(name = "nombre", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("nombre")
  public @Nullable String getNombre() {
    return nombre;
  }

  @JsonProperty("nombre")
  public void setNombre(@Nullable String nombre) {
    this.nombre = nombre;
  }

  public Pase precio(@Nullable Float precio) {
    this.precio = precio;
    return this;
  }

  /**
   * Get precio
   * @return precio
   */
  
  @Schema(name = "precio", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("precio")
  public @Nullable Float getPrecio() {
    return precio;
  }

  @JsonProperty("precio")
  public void setPrecio(@Nullable Float precio) {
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
    Pase pase = (Pase) o;
    return Objects.equals(this.idPase, pase.idPase) &&
        Objects.equals(this.nombre, pase.nombre) &&
        Objects.equals(this.precio, pase.precio);
  }

  @Override
  public int hashCode() {
    return Objects.hash(idPase, nombre, precio);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class Pase {\n");
    sb.append("    idPase: ").append(toIndentedString(idPase)).append("\n");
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

