package com.dettavo.feature.project.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

/** A split at a time on a clip. */
public record SplitPoint(@NotBlank String clipId, @Min(0) long atMs) {
}
