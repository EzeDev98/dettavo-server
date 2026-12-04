package com.dettavo.common.process;

import java.util.concurrent.atomic.AtomicBoolean;

/** A flag that asks a running job or process to stop. */
public class CancellationToken {

    private final AtomicBoolean cancelled = new AtomicBoolean();

    public void cancel() {
        cancelled.set(true);
    }

    public boolean isCancelled() {
        return cancelled.get();
    }

    public static CancellationToken none() {
        return new CancellationToken();
    }
}
