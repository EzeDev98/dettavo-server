package com.dettavo.common.exception;

/** Thrown when the disk lacks room for an upload plus the reserve. */
public class InsufficientDiskSpaceException extends RuntimeException {

    private final long requiredBytes;
    private final long availableBytes;

    public InsufficientDiskSpaceException(long requiredBytes, long availableBytes) {
        super("Not enough disk space: " + requiredBytes + " bytes needed, " + availableBytes + " available");
        this.requiredBytes = requiredBytes;
        this.availableBytes = availableBytes;
    }

    public long getRequiredBytes() {
        return requiredBytes;
    }

    public long getAvailableBytes() {
        return availableBytes;
    }
}
