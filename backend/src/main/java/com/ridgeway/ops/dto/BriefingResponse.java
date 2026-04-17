package com.ridgeway.ops.dto;

import com.ridgeway.ops.model.Severity;
import java.time.LocalDateTime;
import java.util.List;

public record BriefingResponse(
    Long id,
    LocalDateTime generatedAt,
    String executiveSummary,
    String overallRiskLevel,
    BriefingStats stats,
    List<IncidentSummary> incidents,
    List<FollowUpAction> followUps,
    DroneReport droneReport
) {
    public record BriefingStats(
        int totalEvents,
        int totalIncidents,
        int escalations,
        int harmless,
        int pendingFollowUp
    ) {}

    public record IncidentSummary(
        Long id,
        String title,
        Severity severity,
        String status,
        String summary,
        String aiAnalysis,
        String recommendation,
        String droneFindings,
        boolean needsFollowUp,
        String zone,
        String timeRange,
        List<EventSummary> events
    ) {}

    public record EventSummary(
        Long id,
        String type,
        LocalDateTime timestamp,
        String location,
        String description,
        String severity
    ) {}

    public record FollowUpAction(
        String description,
        String priority,
        String assignee,
        String relatedIncident
    ) {}

    public record DroneReport(
        int totalPatrols,
        int reactivePatrols,
        List<PatrolSummary> patrols
    ) {}

    public record PatrolSummary(
        String patrolId,
        LocalDateTime startTime,
        String zones,
        String findings,
        boolean reactive
    ) {}
}
