package com.dettavo.common.process;

import java.time.Duration;
import java.util.List;

/** How a process ended: exit code, elapsed time, whether it was cancelled and its last error lines. */
public record ProcessResult(int exitCode, Duration elapsed, boolean cancelled, List<String> standardErrorTail) {
}
