package com.dettavo.common.process;

import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.function.Consumer;

/** One native process to run: command, working directory, timeout, output listeners and log file. */
public record ProcessSpecification(List<String> command,
                                   Path workingDirectory,
                                   Duration timeout,
                                   Consumer<String> onStandardOutputLine,
                                   Consumer<String> onStandardErrorLine,
                                   Path logFile) {

    public ProcessSpecification {
        if (command == null || command.isEmpty()) {
            throw new IllegalArgumentException("A process needs a command");
        }
        command = List.copyOf(command);
    }

    public static ProcessSpecification of(List<String> command, Duration timeout) {
        return new ProcessSpecification(command, null, timeout, null, null, null);
    }

    public String toolName() {
        return Path.of(command.getFirst()).getFileName().toString();
    }
}
