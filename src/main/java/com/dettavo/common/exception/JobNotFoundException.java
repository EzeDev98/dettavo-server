package com.dettavo.common.exception;

import java.util.UUID;

/** Thrown when no job has the given id. */
public class JobNotFoundException extends RuntimeException {

    public JobNotFoundException(UUID jobId) {
        super("Job " + jobId + " does not exist");
    }
}
