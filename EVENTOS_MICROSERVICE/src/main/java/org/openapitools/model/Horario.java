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
 * Horario
 */

@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", date = "2026-10-19T19:06:02.975984800+02:00[Europe/Madrid]", comments = "Generator version: 7.26.0")
public class Horario {

  private @Nullable String artist;

  private @Nullable String time;

  private @Nullable String stage;

  public Horario artist(@Nullable String artist) {
    this.artist = artist;
    return this;
  }

  /**
   * Get artist
   * @return artist
   */
  
  @Schema(name = "artist", example = "Martin Garrix", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("artist")
  public @Nullable String getArtist() {
    return artist;
  }

  @JsonProperty("artist")
  public void setArtist(@Nullable String artist) {
    this.artist = artist;
  }

  public Horario time(@Nullable String time) {
    this.time = time;
    return this;
  }

  /**
   * Get time
   * @return time
   */
  
  @Schema(name = "time", example = "22:00 – 00:00", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("time")
  public @Nullable String getTime() {
    return time;
  }

  @JsonProperty("time")
  public void setTime(@Nullable String time) {
    this.time = time;
  }

  public Horario stage(@Nullable String stage) {
    this.stage = stage;
    return this;
  }

  /**
   * Get stage
   * @return stage
   */
  
  @Schema(name = "stage", example = "Main Stage", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("stage")
  public @Nullable String getStage() {
    return stage;
  }

  @JsonProperty("stage")
  public void setStage(@Nullable String stage) {
    this.stage = stage;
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
    return Objects.equals(this.artist, horario.artist) &&
        Objects.equals(this.time, horario.time) &&
        Objects.equals(this.stage, horario.stage);
  }

  @Override
  public int hashCode() {
    return Objects.hash(artist, time, stage);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class Horario {\n");
    sb.append("    artist: ").append(toIndentedString(artist)).append("\n");
    sb.append("    time: ").append(toIndentedString(time)).append("\n");
    sb.append("    stage: ").append(toIndentedString(stage)).append("\n");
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

