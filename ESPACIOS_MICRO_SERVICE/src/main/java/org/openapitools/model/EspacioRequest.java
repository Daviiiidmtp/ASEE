package org.openapitools.model;

import java.net.URI;
import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonCreator;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.openapitools.jackson.nullable.JsonNullable;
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
 * Datos para crear o actualizar un espacio.
 */

@Schema(name = "EspacioRequest", description = "Datos para crear o actualizar un espacio.")
@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", date = "2026-10-19T19:10:40.663180100+02:00[Europe/Madrid]", comments = "Generator version: 7.26.0")
public class EspacioRequest {

  private String id;

  private @Nullable String espacioId;

  private String tipo;

  private @Nullable String tamaño;

  private @Nullable String ubicacion;

  private @Nullable String dimensiones;

  private Float precio;

  private Integer capacidadMaxima;

  private Boolean disponibilidad = true;

  private Integer idFestival;

  private JsonNullable<String> descripcion = JsonNullable.<String>undefined();

  private List<String> servicios = new ArrayList<>();

  public EspacioRequest() {
    super();
  }

  /**
   * Constructor with only required parameters
   */
  public EspacioRequest(String id, String tipo, Float precio, Integer capacidadMaxima, Boolean disponibilidad, Integer idFestival) {
    this.id = id;
    this.tipo = tipo;
    this.precio = precio;
    this.capacidadMaxima = capacidadMaxima;
    this.disponibilidad = disponibilidad;
    this.idFestival = idFestival;
  }

  public EspacioRequest id(String id) {
    this.id = id;
    return this;
  }

  /**
   * Identificador único del espacio.
   * @return id
   */
  @NotNull 
  @Schema(name = "id", example = "espacio-001", description = "Identificador único del espacio.", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("id")
  public String getId() {
    return id;
  }

  @JsonProperty("id")
  public void setId(String id) {
    this.id = id;
  }

  public EspacioRequest espacioId(@Nullable String espacioId) {
    this.espacioId = espacioId;
    return this;
  }

  /**
   * Get espacioId
   * @return espacioId
   */
  
  @Schema(name = "espacio_id", accessMode = Schema.AccessMode.READ_ONLY, example = "espacio-001", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("espacio_id")
  public @Nullable String getEspacioId() {
    return espacioId;
  }

  @JsonProperty("espacio_id")
  public void setEspacioId(@Nullable String espacioId) {
    this.espacioId = espacioId;
  }

  public EspacioRequest tipo(String tipo) {
    this.tipo = tipo;
    return this;
  }

  /**
   * Tipo de recinto o área física.
   * @return tipo
   */
  @NotNull 
  @Schema(name = "tipo", example = "puesto gastronómico", description = "Tipo de recinto o área física.", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("tipo")
  public String getTipo() {
    return tipo;
  }

  @JsonProperty("tipo")
  public void setTipo(String tipo) {
    this.tipo = tipo;
  }

  public EspacioRequest tamaño(@Nullable String tamaño) {
    this.tamaño = tamaño;
    return this;
  }

  /**
   * Tamaño comercial del espacio.
   * @return tamaño
   */
  
  @Schema(name = "tamaño", example = "mediano", description = "Tamaño comercial del espacio.", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("tamaño")
  public @Nullable String getTamaño() {
    return tamaño;
  }

  @JsonProperty("tamaño")
  public void setTamaño(@Nullable String tamaño) {
    this.tamaño = tamaño;
  }

  public EspacioRequest ubicacion(@Nullable String ubicacion) {
    this.ubicacion = ubicacion;
    return this;
  }

  /**
   * Get ubicacion
   * @return ubicacion
   */
  
  @Schema(name = "ubicacion", example = "Zona de restauración", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("ubicacion")
  public @Nullable String getUbicacion() {
    return ubicacion;
  }

  @JsonProperty("ubicacion")
  public void setUbicacion(@Nullable String ubicacion) {
    this.ubicacion = ubicacion;
  }

  public EspacioRequest dimensiones(@Nullable String dimensiones) {
    this.dimensiones = dimensiones;
    return this;
  }

  /**
   * Get dimensiones
   * @return dimensiones
   */
  
  @Schema(name = "dimensiones", example = "3x3 m", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("dimensiones")
  public @Nullable String getDimensiones() {
    return dimensiones;
  }

  @JsonProperty("dimensiones")
  public void setDimensiones(@Nullable String dimensiones) {
    this.dimensiones = dimensiones;
  }

  public EspacioRequest precio(Float precio) {
    this.precio = precio;
    return this;
  }

  /**
   * Get precio
   * minimum: 0
   * @return precio
   */
  @NotNull @DecimalMin(value = "0") 
  @Schema(name = "precio", example = "350.0", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("precio")
  public Float getPrecio() {
    return precio;
  }

  @JsonProperty("precio")
  public void setPrecio(Float precio) {
    this.precio = precio;
  }

  public EspacioRequest capacidadMaxima(Integer capacidadMaxima) {
    this.capacidadMaxima = capacidadMaxima;
    return this;
  }

  /**
   * Capacidad máxima de personas o puestos permitidos.
   * minimum: 1
   * @return capacidadMaxima
   */
  @NotNull @Min(value = 1) 
  @Schema(name = "capacidad_maxima", example = "100", description = "Capacidad máxima de personas o puestos permitidos.", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("capacidad_maxima")
  public Integer getCapacidadMaxima() {
    return capacidadMaxima;
  }

  @JsonProperty("capacidad_maxima")
  public void setCapacidadMaxima(Integer capacidadMaxima) {
    this.capacidadMaxima = capacidadMaxima;
  }

  public EspacioRequest disponibilidad(Boolean disponibilidad) {
    this.disponibilidad = disponibilidad;
    return this;
  }

  /**
   * Get disponibilidad
   * @return disponibilidad
   */
  @NotNull 
  @Schema(name = "disponibilidad", example = "true", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("disponibilidad")
  public Boolean getDisponibilidad() {
    return disponibilidad;
  }

  @JsonProperty("disponibilidad")
  public void setDisponibilidad(Boolean disponibilidad) {
    this.disponibilidad = disponibilidad;
  }

  public EspacioRequest idFestival(Integer idFestival) {
    this.idFestival = idFestival;
    return this;
  }

  /**
   * Festival al que pertenece el espacio (id_festival del microservicio de Eventos).
   * minimum: 1
   * @return idFestival
   */
  @NotNull @Min(value = 1) 
  @Schema(name = "id_festival", example = "1", description = "Festival al que pertenece el espacio (id_festival del microservicio de Eventos).", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("id_festival")
  public Integer getIdFestival() {
    return idFestival;
  }

  @JsonProperty("id_festival")
  public void setIdFestival(Integer idFestival) {
    this.idFestival = idFestival;
  }

  public EspacioRequest descripcion(String descripcion) {
    this.descripcion = JsonNullable.of(descripcion);
    return this;
  }

  /**
   * Get descripcion
   * @return descripcion
   */
  
  @Schema(name = "descripcion", requiredMode = Schema.RequiredMode.NOT_REQUIRED, nullable = true)
  @JsonProperty("descripcion")
  public JsonNullable<String> getDescripcion() {
    return descripcion;
  }

  public void setDescripcion(JsonNullable<String> descripcion) {
    this.descripcion = descripcion;
  }

  public EspacioRequest servicios(List<String> servicios) {
    this.servicios = servicios;
    return this;
  }

  public EspacioRequest addServiciosItem(String serviciosItem) {
    if (this.servicios == null) {
      this.servicios = new ArrayList<>();
    }
    this.servicios.add(serviciosItem);
    return this;
  }

  /**
   * Servicios de instalación disponibles en el espacio.
   * @return servicios
   */
  
  @Schema(name = "servicios", description = "Servicios de instalación disponibles en el espacio.", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("servicios")
  public List<String> getServicios() {
    return servicios;
  }

  @JsonProperty("servicios")
  public void setServicios(List<String> servicios) {
    this.servicios = servicios;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    EspacioRequest espacioRequest = (EspacioRequest) o;
    return Objects.equals(this.id, espacioRequest.id) &&
        Objects.equals(this.espacioId, espacioRequest.espacioId) &&
        Objects.equals(this.tipo, espacioRequest.tipo) &&
        Objects.equals(this.tamaño, espacioRequest.tamaño) &&
        Objects.equals(this.ubicacion, espacioRequest.ubicacion) &&
        Objects.equals(this.dimensiones, espacioRequest.dimensiones) &&
        Objects.equals(this.precio, espacioRequest.precio) &&
        Objects.equals(this.capacidadMaxima, espacioRequest.capacidadMaxima) &&
        Objects.equals(this.disponibilidad, espacioRequest.disponibilidad) &&
        Objects.equals(this.idFestival, espacioRequest.idFestival) &&
        equalsNullable(this.descripcion, espacioRequest.descripcion) &&
        Objects.equals(this.servicios, espacioRequest.servicios);
  }

  private static <T> boolean equalsNullable(JsonNullable<T> a, JsonNullable<T> b) {
    return a == b || (a != null && b != null && a.isPresent() && b.isPresent() && Objects.deepEquals(a.get(), b.get()));
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, espacioId, tipo, tamaño, ubicacion, dimensiones, precio, capacidadMaxima, disponibilidad, idFestival, hashCodeNullable(descripcion), servicios);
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
    sb.append("class EspacioRequest {\n");
    sb.append("    id: ").append(toIndentedString(id)).append("\n");
    sb.append("    espacioId: ").append(toIndentedString(espacioId)).append("\n");
    sb.append("    tipo: ").append(toIndentedString(tipo)).append("\n");
    sb.append("    tamaño: ").append(toIndentedString(tamaño)).append("\n");
    sb.append("    ubicacion: ").append(toIndentedString(ubicacion)).append("\n");
    sb.append("    dimensiones: ").append(toIndentedString(dimensiones)).append("\n");
    sb.append("    precio: ").append(toIndentedString(precio)).append("\n");
    sb.append("    capacidadMaxima: ").append(toIndentedString(capacidadMaxima)).append("\n");
    sb.append("    disponibilidad: ").append(toIndentedString(disponibilidad)).append("\n");
    sb.append("    idFestival: ").append(toIndentedString(idFestival)).append("\n");
    sb.append("    descripcion: ").append(toIndentedString(descripcion)).append("\n");
    sb.append("    servicios: ").append(toIndentedString(servicios)).append("\n");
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

