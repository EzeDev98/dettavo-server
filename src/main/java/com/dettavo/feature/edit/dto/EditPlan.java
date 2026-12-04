package com.dettavo.feature.edit.dto;

import java.util.List;

/** The cuts and keep segments of a timeline, with its edited, removed and total length. */
public record EditPlan(List<Cut> cuts, List<KeepSegment> keepSegments, long editedMs, long removedMs, long timelineMs) {

    public EditPlan {
        cuts = List.copyOf(cuts);
        keepSegments = List.copyOf(keepSegments);
    }
}
