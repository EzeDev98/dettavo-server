package com.dettavo.feature.project.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/** The file name and size of a clip to register before its upload. */
public record AddClipRequest(@NotBlank @Size(max = 255) String fileName, @Positive long sizeBytes) {
}
