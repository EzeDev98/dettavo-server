package com.dettavo.common.exception;

/** Thrown when a clip's state does not allow the requested action. */
public class ClipStateConflictException extends RuntimeException {

    public ClipStateConflictException(String message) {
        super(message);
    }
}
