package org.openapitools.model;

import java.net.URI;
import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonTypeName;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.springframework.lang.Nullable;
import org.openapitools.jackson.nullable.JsonNullable;
import java.time.OffsetDateTime;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.media.Schema;


import java.util.*;
import jakarta.annotation.Generated;

/**
 * GetServicios200Response
 */

@JsonTypeName("get_servicios_200_response")
@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", date = "2026-10-19T19:06:02.975984800+02:00[Europe/Madrid]", comments = "Generator version: 7.26.0")
public class GetServicios200Response {

  private List<String> servicios = new ArrayList<>();

  public GetServicios200Response servicios(List<String> servicios) {
    this.servicios = servicios;
    return this;
  }

  public GetServicios200Response addServiciosItem(String serviciosItem) {
    if (this.servicios == null) {
      this.servicios = new ArrayList<>();
    }
    this.servicios.add(serviciosItem);
    return this;
  }

  /**
   * Get servicios
   * @return servicios
   */
  
  @Schema(name = "servicios", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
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
    GetServicios200Response getServicios200Response = (GetServicios200Response) o;
    return Objects.equals(this.servicios, getServicios200Response.servicios);
  }

  @Override
  public int hashCode() {
    return Objects.hash(servicios);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class GetServicios200Response {\n");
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

