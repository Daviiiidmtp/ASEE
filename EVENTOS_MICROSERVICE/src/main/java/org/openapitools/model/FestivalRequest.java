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
 * FestivalRequest
 */

@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", date = "2026-10-19T19:06:02.975984800+02:00[Europe/Madrid]", comments = "Generator version: 7.26.0")
public class FestivalRequest {

  private String nombreEvento;

  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
  private OffsetDateTime fechaInicio;

  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
  private OffsetDateTime fechaFin;

  private String ubicacion;

  private @Nullable String espaciosUtilizados;

  private List<@Valid Horario> horarios = new ArrayList<>();

  private @Nullable String idPatrocinador;

  private @Nullable String descripcion;

  private @Nullable String urlImagen;

  private List<Integer> idsPases = new ArrayList<>();

  public FestivalRequest() {
    super();
  }

  /**
   * Constructor with only required parameters
   */
  public FestivalRequest(String nombreEvento, OffsetDateTime fechaInicio, OffsetDateTime fechaFin, String ubicacion) {
    this.nombreEvento = nombreEvento;
    this.fechaInicio = fechaInicio;
    this.fechaFin = fechaFin;
    this.ubicacion = ubicacion;
  }

  public FestivalRequest nombreEvento(String nombreEvento) {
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

  public FestivalRequest fechaInicio(OffsetDateTime fechaInicio) {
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

  public FestivalRequest fechaFin(OffsetDateTime fechaFin) {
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

  public FestivalRequest ubicacion(String ubicacion) {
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

  public FestivalRequest espaciosUtilizados(@Nullable String espaciosUtilizados) {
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

  public FestivalRequest horarios(List<@Valid Horario> horarios) {
    this.horarios = horarios;
    return this;
  }

  public FestivalRequest addHorariosItem(Horario horariosItem) {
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

  public FestivalRequest idPatrocinador(@Nullable String idPatrocinador) {
    this.idPatrocinador = idPatrocinador;
    return this;
  }

  /**
   * ID del usuario patrocinador asociado
   * @return idPatrocinador
   */
  
  @Schema(name = "id_patrocinador", description = "ID del usuario patrocinador asociado", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("id_patrocinador")
  public @Nullable String getIdPatrocinador() {
    return idPatrocinador;
  }

  @JsonProperty("id_patrocinador")
  public void setIdPatrocinador(@Nullable String idPatrocinador) {
    this.idPatrocinador = idPatrocinador;
  }

  public FestivalRequest descripcion(@Nullable String descripcion) {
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

  public FestivalRequest urlImagen(@Nullable String urlImagen) {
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

  public FestivalRequest idsPases(List<Integer> idsPases) {
    this.idsPases = idsPases;
    return this;
  }

  public FestivalRequest addIdsPasesItem(Integer idsPasesItem) {
    if (this.idsPases == null) {
      this.idsPases = new ArrayList<>();
    }
    this.idsPases.add(idsPasesItem);
    return this;
  }

  /**
   * Lista de IDs de los pases asociados al festival
   * @return idsPases
   */
  
  @Schema(name = "ids_pases", description = "Lista de IDs de los pases asociados al festival", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("ids_pases")
  public List<Integer> getIdsPases() {
    return idsPases;
  }

  @JsonProperty("ids_pases")
  public void setIdsPases(List<Integer> idsPases) {
    this.idsPases = idsPases;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    FestivalRequest festivalRequest = (FestivalRequest) o;
    return Objects.equals(this.nombreEvento, festivalRequest.nombreEvento) &&
        Objects.equals(this.fechaInicio, festivalRequest.fechaInicio) &&
        Objects.equals(this.fechaFin, festivalRequest.fechaFin) &&
        Objects.equals(this.ubicacion, festivalRequest.ubicacion) &&
        Objects.equals(this.espaciosUtilizados, festivalRequest.espaciosUtilizados) &&
        Objects.equals(this.horarios, festivalRequest.horarios) &&
        Objects.equals(this.idPatrocinador, festivalRequest.idPatrocinador) &&
        Objects.equals(this.descripcion, festivalRequest.descripcion) &&
        Objects.equals(this.urlImagen, festivalRequest.urlImagen) &&
        Objects.equals(this.idsPases, festivalRequest.idsPases);
  }

  @Override
  public int hashCode() {
    return Objects.hash(nombreEvento, fechaInicio, fechaFin, ubicacion, espaciosUtilizados, horarios, idPatrocinador, descripcion, urlImagen, idsPases);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class FestivalRequest {\n");
    sb.append("    nombreEvento: ").append(toIndentedString(nombreEvento)).append("\n");
    sb.append("    fechaInicio: ").append(toIndentedString(fechaInicio)).append("\n");
    sb.append("    fechaFin: ").append(toIndentedString(fechaFin)).append("\n");
    sb.append("    ubicacion: ").append(toIndentedString(ubicacion)).append("\n");
    sb.append("    espaciosUtilizados: ").append(toIndentedString(espaciosUtilizados)).append("\n");
    sb.append("    horarios: ").append(toIndentedString(horarios)).append("\n");
    sb.append("    idPatrocinador: ").append(toIndentedString(idPatrocinador)).append("\n");
    sb.append("    descripcion: ").append(toIndentedString(descripcion)).append("\n");
    sb.append("    urlImagen: ").append(toIndentedString(urlImagen)).append("\n");
    sb.append("    idsPases: ").append(toIndentedString(idsPases)).append("\n");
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

