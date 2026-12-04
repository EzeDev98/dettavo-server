package com.dettavo.feature.edit.dto;

/** One kept range of a clip, with its place on the timeline and in the edited result. */
public record KeepSegment(String clipId, long startMs, long endMs, long timelineStartMs, long editedStartMs) {
}
