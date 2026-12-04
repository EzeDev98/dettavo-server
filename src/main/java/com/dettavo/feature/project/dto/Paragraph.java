package com.dettavo.feature.project.dto;

/** A run of words shown as one paragraph of the transcript. */
public record Paragraph(String id, String firstWordId, String lastWordId) {
}
