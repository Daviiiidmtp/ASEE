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
 * ArtistaResumeResponse
 */

@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", date = "2026-10-19T19:06:02.975984800+02:00[Europe/Madrid]", comments = "Generator version: 7.26.0")
public class ArtistaResumeResponse {

  private Integer idArtista;

  private String nombre;

  public ArtistaResumeResponse() {
    super();
  }

  /**
   * Constructor with only required parameters
   */
  public ArtistaResumeResponse(Integer idArtista, String nombre) {
    this.idArtista = idArtista;
    this.nombre = nombre;
  }

  public ArtistaResumeResponse idArtista(Integer idArtista) {
    this.idArtista = idArtista;
    return this;
  }

  /**
   * Get idArtista
   * minimum: 1
   * @return idArtista
   */
  @NotNull @Min(value = 1) 
  @Schema(name = "id_artista", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("id_artista")
  public Integer getIdArtista() {
    return idArtista;
  }

  @JsonProperty("id_artista")
  public void setIdArtista(Integer idArtista) {
    this.idArtista = idArtista;
  }

  public ArtistaResumeResponse nombre(String nombre) {
    this.nombre = nombre;
    return this;
  }

  /**
   * Get nombre
   * @return nombre
   */
  @NotNull 
  @Schema(name = "nombre", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("nombre")
  public String getNombre() {
    return nombre;
  }

  @JsonProperty("nombre")
  public void setNombre(String nombre) {
    this.nombre = nombre;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    ArtistaResumeResponse artistaResumeResponse = (ArtistaResumeResponse) o;
    return Objects.equals(this.idArtista, artistaResumeResponse.idArtista) &&
        Objects.equals(this.nombre, artistaResumeResponse.nombre);
  }

  @Override
  public int hashCode() {
    return Objects.hash(idArtista, nombre);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class ArtistaResumeResponse {\n");
    sb.append("    idArtista: ").append(toIndentedString(idArtista)).append("\n");
    sb.append("    nombre: ").append(toIndentedString(nombre)).append("\n");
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

