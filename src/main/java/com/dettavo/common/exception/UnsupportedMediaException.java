package com.dettavo.common.exception;

/** Thrown when a file cannot be read or has no audio track. */
public class UnsupportedMediaException extends RuntimeException {

    public UnsupportedMediaException(String message) {
        super(message);
    }
}
