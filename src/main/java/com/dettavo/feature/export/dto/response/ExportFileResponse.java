package com.dettavo.feature.export.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;

/** One finished export: file name, size, length and creation time. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ExportFileResponse(String file, long bytes, Long durationMs, Instant createdAt) {
}
