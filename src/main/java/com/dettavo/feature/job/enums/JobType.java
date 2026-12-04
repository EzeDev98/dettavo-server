package com.dettavo.feature.job.enums;

/** The kinds of job the queue runs. */
public enum JobType {
    PREPARE_MEDIA,
    TRANSCRIBE,
    EXPORT,
    DEVELOPMENT_SLEEP;

    public boolean isPerClip() {
        return this != EXPORT;
    }
}
