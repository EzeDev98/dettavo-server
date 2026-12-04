package com.dettavo.common.exception;

import java.util.UUID;

/** Thrown when no project has the given id. */
public class ProjectNotFoundException extends RuntimeException {

    public ProjectNotFoundException(UUID projectId) {
        super("Project " + projectId + " does not exist");
    }
}
