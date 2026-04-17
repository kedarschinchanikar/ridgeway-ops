package com.ridgeway.ops.service;

import com.ridgeway.ops.dto.BriefingResponse;
import com.ridgeway.ops.dto.BriefingResponse.*;
import com.ridgeway.ops.model.*;
import com.ridgeway.ops.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class BriefingService {

    private final SecurityEventRepository eventRepo;
    private final IncidentRepository incidentRepo;
    private final DronePatrolRepository droneRepo;
    private final AiAnalysisService aiService;

    public BriefingResponse generateMorningBriefing() {
        LocalDateTime nightStart = LocalDateTime.of(LocalDate.of(2026, 4, 16), LocalTime.of(22, 0));
        LocalDateTime nightEnd = LocalDateTime.of(LocalDate.of(2026, 4, 17), LocalTime.of(6, 0));

        List<SecurityEvent> allEvents = eventRepo.findByTimestampBetweenOrderByTimestampAsc(nightStart, nightEnd);
        List<Incident> allIncidents = incidentRepo.findAll();
        List<DronePatrol> allPatrols = droneRepo.findAll();

        String executiveSummary = aiService.generateExecutiveSummary(allIncidents, allEvents);

        List<IncidentSummary> incidentSummaries = allIncidents.stream()
                .sorted(Comparator.comparing(Incident::getSeverity))
                .map(this::toIncidentSummary)
                .toList();

        List<FollowUpAction> followUps = buildFollowUps(allIncidents);

        DroneReport droneReport = buildDroneReport(allPatrols);

        BriefingStats stats = new BriefingStats(
                allEvents.size(),
                allIncidents.size(),
                (int) allIncidents.stream().filter(Incident::isEscalated).count(),
                (int) allIncidents.stream().filter(i -> i.getStatus() == IncidentStatus.DISMISSED || i.getStatus() == IncidentStatus.RESOLVED).count(),
                (int) allIncidents.stream().filter(Incident::isNeedsFollowUp).count()
        );

        String overallRisk = allIncidents.stream().anyMatch(i -> i.getSeverity() == Severity.CRITICAL) ? "CRITICAL"
                : allIncidents.stream().anyMatch(i -> i.getSeverity() == Severity.HIGH) ? "ELEVATED"
                : "NORMAL";

        return new BriefingResponse(
                1L,
                LocalDateTime.now(),
                executiveSummary,
                overallRisk,
                stats,
                incidentSummaries,
                followUps,
                droneReport
        );
    }

    private IncidentSummary toIncidentSummary(Incident incident) {
        List<EventSummary> eventSummaries = incident.getEvents().stream()
                .sorted(Comparator.comparing(SecurityEvent::getTimestamp))
                .map(e -> new EventSummary(
                        e.getId(),
                        e.getEventType().name(),
                        e.getTimestamp(),
                        e.getLocation(),
                        e.getDescription(),
                        e.getSeverity().name()
                ))
                .toList();

        DateTimeFormatter tf = DateTimeFormatter.ofPattern("HH:mm");
        String timeRange = incident.getEvents().stream()
                .map(SecurityEvent::getTimestamp)
                .min(Comparator.naturalOrder())
                .map(t -> t.format(tf))
                .orElse("--") +
                " - " +
                incident.getEvents().stream()
                .map(SecurityEvent::getTimestamp)
                .max(Comparator.naturalOrder())
                .map(t -> t.format(tf))
                .orElse("--");

        return new IncidentSummary(
                incident.getId(),
                incident.getTitle(),
                incident.getSeverity(),
                incident.getStatus().name(),
                incident.getSummary(),
                incident.getAiAnalysis(),
                incident.getRecommendation(),
                incident.getDroneFindings(),
                incident.isNeedsFollowUp(),
                incident.getZone(),
                timeRange,
                eventSummaries
        );
    }

    private List<FollowUpAction> buildFollowUps(List<Incident> incidents) {
        List<FollowUpAction> followUps = new ArrayList<>();

        for (Incident incident : incidents) {
            if (incident.isNeedsFollowUp()) {
                if (incident.getTitle().contains("Block C")) {
                    followUps.add(new FollowUpAction(
                            "Contact Meridian Contractors to identify driver of RDG-4471 and reason for overnight visit",
                            "HIGH", "Security Lead", incident.getTitle()));
                    followUps.add(new FollowUpAction(
                            "Verify badge holder Arjun Mehta's credential status and employment",
                            "HIGH", "Access Control Admin", incident.getTitle()));
                    followUps.add(new FollowUpAction(
                            "Review Block C storage inventory for discrepancies",
                            "MEDIUM", "Warehouse Manager", incident.getTitle()));
                    followUps.add(new FollowUpAction(
                            "Add vehicle RDG-4471 to after-hours watchlist",
                            "MEDIUM", "Security Systems", incident.getTitle()));
                }
            }
        }

        followUps.add(new FollowUpAction(
                "Recalibrate fence sensor FV-0312 for higher wind tolerance",
                "LOW", "Maintenance", "Gate 3 Fence Vibration Alert"));

        return followUps;
    }

    private DroneReport buildDroneReport(List<DronePatrol> patrols) {
        List<PatrolSummary> patrolSummaries = patrols.stream()
                .sorted(Comparator.comparing(DronePatrol::getStartTime))
                .map(p -> new PatrolSummary(
                        p.getPatrolId(),
                        p.getStartTime(),
                        p.getZones(),
                        p.getFindings(),
                        p.isReactive()
                ))
                .toList();

        return new DroneReport(
                patrols.size(),
                (int) patrols.stream().filter(DronePatrol::isReactive).count(),
                patrolSummaries
        );
    }
}
