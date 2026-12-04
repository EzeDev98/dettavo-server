package com.dettavo.feature.project.dto;

/** One spoken word with its times on the clip, in milliseconds. */
public record Word(String id, String text, long startMs, long endMs, double confidence) {
}
