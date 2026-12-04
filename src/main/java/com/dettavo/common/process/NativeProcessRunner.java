package com.dettavo.common.process;

/** Runs a native process to the end, with cancellation, a time limit and a log file. */
public interface NativeProcessRunner {

    ProcessResult run(ProcessSpecification specification, CancellationToken cancellationToken);
}
