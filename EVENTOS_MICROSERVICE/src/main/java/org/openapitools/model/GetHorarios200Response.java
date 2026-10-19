package org.openapitools.model;

import java.net.URI;
import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonTypeName;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.openapitools.model.Horario;
import org.springframework.lang.Nullable;
import org.openapitools.jackson.nullable.JsonNullable;
import java.time.OffsetDateTime;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.media.Schema;


import java.util.*;
import jakarta.annotation.Generated;

/**
 * GetHorarios200Response
 */

@JsonTypeName("get_horarios_200_response")
@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", date = "2026-10-19T19:06:02.975984800+02:00[Europe/Madrid]", comments = "Generator version: 7.26.0")
public class GetHorarios200Response {

  private List<@Valid Horario> horarios = new ArrayList<>();

  public GetHorarios200Response horarios(List<@Valid Horario> horarios) {
    this.horarios = horarios;
    return this;
  }

  public GetHorarios200Response addHorariosItem(Horario horariosItem) {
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

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    GetHorarios200Response getHorarios200Response = (GetHorarios200Response) o;
    return Objects.equals(this.horarios, getHorarios200Response.horarios);
  }

  @Override
  public int hashCode() {
    return Objects.hash(horarios);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class GetHorarios200Response {\n");
    sb.append("    horarios: ").append(toIndentedString(horarios)).append("\n");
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

