package com.dettavo.feature.project.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;

/** The cache files of a clip, relative to the clip's folder. */
@Builder(toBuilder = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ClipArtifacts(String audio16k, String thumbnail, String proxy) {
}
