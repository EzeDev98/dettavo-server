package com.dettavo.feature.project.dto;

import com.dettavo.feature.project.enums.ClipState;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;

import java.time.Instant;

/** One added file: its state, source details, cache files and transcript. */
@Builder(toBuilder = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public record Clip(
        String id,
        ClipState state,
        Instant addedAt,
        ClipSource source,
        ClipArtifacts artifacts,
        Transcript transcript,
        String failure) {

    public static String idFor(int number) {
        return String.format("c%02d", number);
    }
}
