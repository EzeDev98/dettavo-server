package com.dettavo.feature.project.enums;

/** Where a clip is in its pipeline, from added to ready or failed. */
public enum ClipState {
    EMPTY,
    UPLOADING,
    PREPARING,
    PREPARED,
    TRANSCRIBING,
    READY,
    FAILED
}
