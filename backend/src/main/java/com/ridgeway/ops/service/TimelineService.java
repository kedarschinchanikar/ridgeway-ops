package com.ridgeway.ops.service;

import com.ridgeway.ops.dto.TimelineResponse;
import com.ridgeway.ops.dto.TimelineResponse.TimelineEntry;
import com.ridgeway.ops.model.*;
import com.ridgeway.ops.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class TimelineService {

    private final SecurityEventRepository eventRepo;
    private final IncidentRepository incidentRepo;

    public TimelineResponse getOvernightTimeline() {
        LocalDateTime nightStart = LocalDateTime.of(LocalDate.of(2026, 4, 16), LocalTime.of(22, 0));
        LocalDateTime nightEnd = LocalDateTime.of(LocalDate.of(2026, 4, 17), LocalTime.of(6, 0));

        List<SecurityEvent> events = eventRepo.findByTimestampBetweenOrderByTimestampAsc(nightStart, nightEnd);
        List<Incident> incidents = incidentRepo.findAll();

        Map<Long, Long> eventToIncident = new HashMap<>();
        for (Incident incident : incidents) {
            for (SecurityEvent event : incident.getEvents()) {
                eventToIncident.put(event.getId(), incident.getId());
            }
        }

        List<TimelineEntry> entries = events.stream()
                .map(e -> new TimelineEntry(
                        e.getId(),
                        e.getEventType().name(),
                        e.getTimestamp(),
                        e.getLocation(),
                        e.getZone(),
                        e.getDescription(),
                        e.getSeverity().name(),
                        e.getSource(),
                        eventToIncident.containsKey(e.getId()),
                        eventToIncident.get(e.getId())
                ))
                .toList();

        return new TimelineResponse(nightStart, nightEnd, events.size(), entries);
    }
}
