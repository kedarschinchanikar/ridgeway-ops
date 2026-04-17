package com.ridgeway.ops.dto;

import com.ridgeway.ops.model.SecurityEvent;
import java.time.LocalDateTime;
import java.util.List;

public record TimelineResponse(
    LocalDateTime periodStart,
    LocalDateTime periodEnd,
    int totalEvents,
    List<TimelineEntry> entries
) {
    public record TimelineEntry(
        Long id,
        String type,
        LocalDateTime timestamp,
        String location,
        String zone,
        String description,
        String severity,
        String source,
        boolean partOfIncident,
        Long incidentId
    ) {}
}
