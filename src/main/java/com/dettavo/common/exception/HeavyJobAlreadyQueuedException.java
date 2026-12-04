package com.dettavo.common.exception;

/** Thrown when a clip or project already has a queued or running job. */
public class HeavyJobAlreadyQueuedException extends RuntimeException {

    public HeavyJobAlreadyQueuedException(String message) {
        super(message);
    }
}
