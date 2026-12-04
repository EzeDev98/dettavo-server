package com.dettavo.common.exception;

import java.nio.file.Path;
import java.util.List;

/** Thrown when a native tool cannot start, exits with an error or times out. */
public class ToolFailedException extends RuntimeException {

    private final String tool;
    private final Path logFile;
    private final List<String> standardErrorTail;

    public ToolFailedException(String tool, String message, Path logFile, List<String> standardErrorTail) {
        super(tool + ": " + message);
        this.tool = tool;
        this.logFile = logFile;
        this.standardErrorTail = standardErrorTail == null ? List.of() : List.copyOf(standardErrorTail);
    }

    public String getTool() {
        return tool;
    }

    public Path getLogFile() {
        return logFile;
    }

    public List<String> getStandardErrorTail() {
        return standardErrorTail;
    }
}
