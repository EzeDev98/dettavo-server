package com.dettavo.common.exception;

import java.util.UUID;

/** Thrown when a project has no clip with the given id. */
public class ClipNotFoundException extends RuntimeException {

    public ClipNotFoundException(UUID projectId, String clipId) {
        super("Clip " + clipId + " does not exist in project " + projectId);
    }
}
