package com.dettavo.feature.project.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** The name of a project to create. */
public record CreateProjectRequest(@NotBlank @Size(max = 120) String name) {
}
