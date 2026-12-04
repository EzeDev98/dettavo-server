package com.dettavo.common.exception;

/** Thrown when a media file of a clip or an export does not exist. */
public class MediaNotFoundException extends RuntimeException {

    public MediaNotFoundException(String message) {
        super(message);
    }
}
