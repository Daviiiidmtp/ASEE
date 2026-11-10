package org.openapitools.model;

import java.net.URI;
import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonCreator;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.openapitools.model.Horario;
import org.openapitools.model.Pase;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.lang.Nullable;
import org.openapitools.jackson.nullable.JsonNullable;
import java.time.OffsetDateTime;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.media.Schema;


import java.util.*;
import jakarta.annotation.Generated;

/**
 * Festival
 */

@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", date = "2026-10-19T19:06:02.975984800+02:00[Europe/Madrid]", comments = "Generator version: 7.26.0")
public class Festival {

  private Integer idFestival;

  private String nombreEvento;

  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
  private OffsetDateTime fechaInicio;

  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
  private OffsetDateTime fechaFin;

  private String ubicacion;

  private @Nullable String espaciosUtilizados;

  private List<@Valid Horario> horarios = new ArrayList<>();

  private List<String> patrocinadores = new ArrayList<>();

  private @Nullable String descripcion;

  private @Nullable String urlImagen;

  private List<@Valid Pase> pases = new ArrayList<>();

  public Festival() {
    super();
  }

  /**
   * Constructor with only required parameters
   */
  public Festival(Integer idFestival, String nombreEvento, OffsetDateTime fechaInicio, OffsetDateTime fechaFin, String ubicacion) {
    this.idFestival = idFestival;
    this.nombreEvento = nombreEvento;
    this.fechaInicio = fechaInicio;
    this.fechaFin = fechaFin;
    this.ubicacion = ubicacion;
  }

  public Festival idFestival(Integer idFestival) {
    this.idFestival = idFestival;
    return this;
  }

  /**
   * Get idFestival
   * minimum: 1
   * @return idFestival
   */
  @NotNull @Min(value = 1) 
  @Schema(name = "id_festival", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("id_festival")
  public Integer getIdFestival() {
    return idFestival;
  }

  @JsonProperty("id_festival")
  public void setIdFestival(Integer idFestival) {
    this.idFestival = idFestival;
  }

  public Festival nombreEvento(String nombreEvento) {
    this.nombreEvento = nombreEvento;
    return this;
  }

  /**
   * Get nombreEvento
   * @return nombreEvento
   */
  @NotNull 
  @Schema(name = "nombre_evento", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("nombre_evento")
  public String getNombreEvento() {
    return nombreEvento;
  }

  @JsonProperty("nombre_evento")
  public void setNombreEvento(String nombreEvento) {
    this.nombreEvento = nombreEvento;
  }

  public Festival fechaInicio(OffsetDateTime fechaInicio) {
    this.fechaInicio = fechaInicio;
    return this;
  }

  /**
   * Get fechaInicio
   * @return fechaInicio
   */
  @NotNull @Valid 
  @Schema(name = "fecha_inicio", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("fecha_inicio")
  public OffsetDateTime getFechaInicio() {
    return fechaInicio;
  }

  @JsonProperty("fecha_inicio")
  public void setFechaInicio(OffsetDateTime fechaInicio) {
    this.fechaInicio = fechaInicio;
  }

  public Festival fechaFin(OffsetDateTime fechaFin) {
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

  public Festival ubicacion(String ubicacion) {
    this.ubicacion = ubicacion;
    return this;
  }

  /**
   * Get ubicacion
   * @return ubicacion
   */
  @NotNull 
  @Schema(name = "ubicacion", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("ubicacion")
  public String getUbicacion() {
    return ubicacion;
  }

  @JsonProperty("ubicacion")
  public void setUbicacion(String ubicacion) {
    this.ubicacion = ubicacion;
  }

  public Festival espaciosUtilizados(@Nullable String espaciosUtilizados) {
    this.espaciosUtilizados = espaciosUtilizados;
    return this;
  }

  /**
   * Get espaciosUtilizados
   * @return espaciosUtilizados
   */
  
  @Schema(name = "espacios_utilizados", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("espacios_utilizados")
  public @Nullable String getEspaciosUtilizados() {
    return espaciosUtilizados;
  }

  @JsonProperty("espacios_utilizados")
  public void setEspaciosUtilizados(@Nullable String espaciosUtilizados) {
    this.espaciosUtilizados = espaciosUtilizados;
  }

  public Festival horarios(List<@Valid Horario> horarios) {
    this.horarios = horarios;
    return this;
  }

  public Festival addHorariosItem(Horario horariosItem) {
    if (this.horarios == null) {
      this.horarios = new ArrayList<>();
    }
    this.horarios.add(horariosItem);
    return this;
  }

  /**
   * Get horarios
   * @return horarios
   */
  
  @Schema(name = "horarios", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("horarios")
  public List<@Valid Horario> getHorarios() {
    return horarios;
  }

  @JsonProperty("horarios")
  public void setHorarios(List<@Valid Horario> horarios) {
    this.horarios = horarios;
  }

  public Festival patrocinadores(List<String> patrocinadores) {
    this.patrocinadores = patrocinadores;
    return this;
  }

  public Festival addPatrocinadoresItem(String patrocinadoresItem) {
    if (this.patrocinadores == null) {
      this.patrocinadores = new ArrayList<>();
    }
    this.patrocinadores.add(patrocinadoresItem);
    return this;
  }

  /**
   * Get patrocinadores
   * @return patrocinadores
   */
  
  @Schema(name = "patrocinadores", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("patrocinadores")
  public List<String> getPatrocinadores() {
    return patrocinadores;
  }

  @JsonProperty("patrocinadores")
  public void setPatrocinadores(List<String> patrocinadores) {
    this.patrocinadores = patrocinadores;
  }

  public Festival descripcion(@Nullable String descripcion) {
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

  public Festival urlImagen(@Nullable String urlImagen) {
    this.urlImagen = urlImagen;
    return this;
  }

  /**
   * Get urlImagen
   * @return urlImagen
   */
  
  @Schema(name = "url_imagen", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("url_imagen")
  public @Nullable String getUrlImagen() {
    return urlImagen;
  }

  @JsonProperty("url_imagen")
  public void setUrlImagen(@Nullable String urlImagen) {
    this.urlImagen = urlImagen;
  }

  public Festival pases(List<@Valid Pase> pases) {
    this.pases = pases;
    return this;
  }

  public Festival addPasesItem(Pase pasesItem) {
    if (this.pases == null) {
      this.pases = new ArrayList<>();
    }
    this.pases.add(pasesItem);
    return this;
  }

  /**
   * Get pases
   * @return pases
   */
  
  @Schema(name = "pases", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("pases")
  public List<@Valid Pase> getPases() {
    return pases;
  }

  @JsonProperty("pases")
  public void setPases(List<@Valid Pase> pases) {
    this.pases = pases;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    Festival festival = (Festival) o;
    return Objects.equals(this.idFestival, festival.idFestival) &&
        Objects.equals(this.nombreEvento, festival.nombreEvento) &&
        Objects.equals(this.fechaInicio, festival.fechaInicio) &&
        Objects.equals(this.fechaFin, festival.fechaFin) &&
        Objects.equals(this.ubicacion, festival.ubicacion) &&
        Objects.equals(this.espaciosUtilizados, festival.espaciosUtilizados) &&
        Objects.equals(this.horarios, festival.horarios) &&
        Objects.equals(this.patrocinadores, festival.patrocinadores) &&
        Objects.equals(this.descripcion, festival.descripcion) &&
        Objects.equals(this.urlImagen, festival.urlImagen) &&
        Objects.equals(this.pases, festival.pases);
  }

  @Override
  public int hashCode() {
    return Objects.hash(idFestival, nombreEvento, fechaInicio, fechaFin, ubicacion, espaciosUtilizados, horarios, patrocinadores, descripcion, urlImagen, pases);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class Festival {\n");
    sb.append("    idFestival: ").append(toIndentedString(idFestival)).append("\n");
    sb.append("    nombreEvento: ").append(toIndentedString(nombreEvento)).append("\n");
    sb.append("    fechaInicio: ").append(toIndentedString(fechaInicio)).append("\n");
    sb.append("    fechaFin: ").append(toIndentedString(fechaFin)).append("\n");
    sb.append("    ubicacion: ").append(toIndentedString(ubicacion)).append("\n");
    sb.append("    espaciosUtilizados: ").append(toIndentedString(espaciosUtilizados)).append("\n");
    sb.append("    horarios: ").append(toIndentedString(horarios)).append("\n");
    sb.append("    patrocinadores: ").append(toIndentedString(patrocinadores)).append("\n");
    sb.append("    descripcion: ").append(toIndentedString(descripcion)).append("\n");
    sb.append("    urlImagen: ").append(toIndentedString(urlImagen)).append("\n");
    sb.append("    pases: ").append(toIndentedString(pases)).append("\n");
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

