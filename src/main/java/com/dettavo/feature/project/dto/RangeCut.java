package com.dettavo.feature.project.dto;

import com.dettavo.feature.project.enums.RangeCutKind;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** A cut of an exact time range of a clip. */
public record RangeCut(@NotBlank String id, @NotBlank String clipId, @Min(0) long startMs, @Min(0) long endMs,
                       @NotNull RangeCutKind kind) {
}
