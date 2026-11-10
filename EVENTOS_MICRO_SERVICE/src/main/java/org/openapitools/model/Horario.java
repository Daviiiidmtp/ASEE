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
 * Franja horaria de actuación. Esquema idéntico al definido en el microservicio de Artistas, propietario de los horarios. 
 */

@Schema(name = "Horario", description = "Franja horaria de actuación. Esquema idéntico al definido en el microservicio de Artistas, propietario de los horarios. ")
@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", date = "2026-10-19T19:06:02.975984800+02:00[Europe/Madrid]", comments = "Generator version: 7.26.0")
public class Horario {

  private Integer idHorario;

  private Integer idFestival;

  private String idEspacio;

  private Integer idArtista;

  private String stage;

  private String hora;

  public Horario() {
    super();
  }

  /**
   * Constructor with only required parameters
   */
  public Horario(Integer idHorario, Integer idFestival, String idEspacio, Integer idArtista, String stage, String hora) {
    this.idHorario = idHorario;
    this.idFestival = idFestival;
    this.idEspacio = idEspacio;
    this.idArtista = idArtista;
    this.stage = stage;
    this.hora = hora;
  }

  public Horario idHorario(Integer idHorario) {
    this.idHorario = idHorario;
    return this;
  }

  /**
   * Get idHorario
   * minimum: 1
   * @return idHorario
   */
  @NotNull @Min(value = 1) 
  @Schema(name = "id_horario", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("id_horario")
  public Integer getIdHorario() {
    return idHorario;
  }

  @JsonProperty("id_horario")
  public void setIdHorario(Integer idHorario) {
    this.idHorario = idHorario;
  }

  public Horario idFestival(Integer idFestival) {
    this.idFestival = idFestival;
    return this;
  }

  /**
   * ID del festival asociado al horario
   * minimum: 1
   * @return idFestival
   */
  @NotNull @Min(value = 1) 
  @Schema(name = "id_festival", description = "ID del festival asociado al horario", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("id_festival")
  public Integer getIdFestival() {
    return idFestival;
  }

  @JsonProperty("id_festival")
  public void setIdFestival(Integer idFestival) {
    this.idFestival = idFestival;
  }

  public Horario idEspacio(String idEspacio) {
    this.idEspacio = idEspacio;
    return this;
  }

  /**
   * ID del espacio asignado al horario
   * @return idEspacio
   */
  @NotNull 
  @Schema(name = "id_espacio", example = "espacio-001", description = "ID del espacio asignado al horario", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("id_espacio")
  public String getIdEspacio() {
    return idEspacio;
  }

  @JsonProperty("id_espacio")
  public void setIdEspacio(String idEspacio) {
    this.idEspacio = idEspacio;
  }

  public Horario idArtista(Integer idArtista) {
    this.idArtista = idArtista;
    return this;
  }

  /**
   * ID del artista asignado al horario
   * minimum: 1
   * @return idArtista
   */
  @NotNull @Min(value = 1) 
  @Schema(name = "id_artista", description = "ID del artista asignado al horario", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("id_artista")
  public Integer getIdArtista() {
    return idArtista;
  }

  @JsonProperty("id_artista")
  public void setIdArtista(Integer idArtista) {
    this.idArtista = idArtista;
  }

  public Horario stage(String stage) {
    this.stage = stage;
    return this;
  }

  /**
   * Nombre del stage asociado al horario
   * @return stage
   */
  @NotNull @Size(min = 1) 
  @Schema(name = "stage", example = "Main Stage", description = "Nombre del stage asociado al horario", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("stage")
  public String getStage() {
    return stage;
  }

  @JsonProperty("stage")
  public void setStage(String stage) {
    this.stage = stage;
  }

  public Horario hora(String hora) {
    this.hora = hora;
    return this;
  }

  /**
   * Hora de inicio en formato HH:MM
   * @return hora
   */
  @NotNull @Pattern(regexp = "^([01][0-9]|2[0-3]):[0-5][0-9]$") 
  @Schema(name = "hora", example = "19:30", description = "Hora de inicio en formato HH:MM", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("hora")
  public String getHora() {
    return hora;
  }

  @JsonProperty("hora")
  public void setHora(String hora) {
    this.hora = hora;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    Horario horario = (Horario) o;
    return Objects.equals(this.idHorario, horario.idHorario) &&
        Objects.equals(this.idFestival, horario.idFestival) &&
        Objects.equals(this.idEspacio, horario.idEspacio) &&
        Objects.equals(this.idArtista, horario.idArtista) &&
        Objects.equals(this.stage, horario.stage) &&
        Objects.equals(this.hora, horario.hora);
  }

  @Override
  public int hashCode() {
    return Objects.hash(idHorario, idFestival, idEspacio, idArtista, stage, hora);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class Horario {\n");
    sb.append("    idHorario: ").append(toIndentedString(idHorario)).append("\n");
    sb.append("    idFestival: ").append(toIndentedString(idFestival)).append("\n");
    sb.append("    idEspacio: ").append(toIndentedString(idEspacio)).append("\n");
    sb.append("    idArtista: ").append(toIndentedString(idArtista)).append("\n");
    sb.append("    stage: ").append(toIndentedString(stage)).append("\n");
    sb.append("    hora: ").append(toIndentedString(hora)).append("\n");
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

