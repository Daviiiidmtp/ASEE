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
 * GetCalendario200ResponseInner
 */

@JsonTypeName("get_calendario_200_response_inner")
@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", date = "2026-10-19T19:06:02.975984800+02:00[Europe/Madrid]", comments = "Generator version: 7.26.0")
public class GetCalendario200ResponseInner {

  private @Nullable String id;

  private @Nullable String titulo;

  private @Nullable String fechas;

  public GetCalendario200ResponseInner id(@Nullable String id) {
    this.id = id;
    return this;
  }

  /**
   * Get id
   * @return id
   */
  
  @Schema(name = "id", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("id")
  public @Nullable String getId() {
    return id;
  }

  @JsonProperty("id")
  public void setId(@Nullable String id) {
    this.id = id;
  }

  public GetCalendario200ResponseInner titulo(@Nullable String titulo) {
    this.titulo = titulo;
    return this;
  }

  /**
   * Get titulo
   * @return titulo
   */
  
  @Schema(name = "titulo", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("titulo")
  public @Nullable String getTitulo() {
    return titulo;
  }

  @JsonProperty("titulo")
  public void setTitulo(@Nullable String titulo) {
    this.titulo = titulo;
  }

  public GetCalendario200ResponseInner fechas(@Nullable String fechas) {
    this.fechas = fechas;
    return this;
  }

  /**
   * Get fechas
   * @return fechas
   */
  
  @Schema(name = "fechas", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("fechas")
  public @Nullable String getFechas() {
    return fechas;
  }

  @JsonProperty("fechas")
  public void setFechas(@Nullable String fechas) {
    this.fechas = fechas;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    GetCalendario200ResponseInner getCalendario200ResponseInner = (GetCalendario200ResponseInner) o;
    return Objects.equals(this.id, getCalendario200ResponseInner.id) &&
        Objects.equals(this.titulo, getCalendario200ResponseInner.titulo) &&
        Objects.equals(this.fechas, getCalendario200ResponseInner.fechas);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, titulo, fechas);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class GetCalendario200ResponseInner {\n");
    sb.append("    id: ").append(toIndentedString(id)).append("\n");
    sb.append("    titulo: ").append(toIndentedString(titulo)).append("\n");
    sb.append("    fechas: ").append(toIndentedString(fechas)).append("\n");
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

