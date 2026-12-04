package com.dettavo.feature.media.dto.response;

/** The layout and status of a video clip's filmstrip image. */
public record FilmstripResponse(String status, long intervalMs, int count, int columns, int tileWidth, int tileHeight) {

    public static final String BUILDING = "BUILDING";
    public static final String READY = "READY";
    public static final String FAILED = "FAILED";
}
