package com.ridgeway.ops.service;

import com.ridgeway.ops.dto.InvestigationResponse;
import com.ridgeway.ops.model.*;
import com.ridgeway.ops.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class InvestigationService {

    private final SecurityEventRepository eventRepo;
    private final IncidentRepository incidentRepo;
    private final AiAnalysisService aiService;

    public InvestigationResponse investigate(String question) {
        LocalDateTime nightStart = LocalDateTime.of(LocalDate.of(2026, 4, 16), LocalTime.of(22, 0));
        LocalDateTime nightEnd = LocalDateTime.of(LocalDate.of(2026, 4, 17), LocalTime.of(6, 0));

        List<SecurityEvent> events = eventRepo.findByTimestampBetweenOrderByTimestampAsc(nightStart, nightEnd);
        List<Incident> incidents = incidentRepo.findAll();

        String answer = aiService.answerInvestigationQuestion(question, events, incidents);

        List<Long> referencedIds = findReferencedEventIds(question, events);
        List<String> followUps = suggestFollowUps(question);

        return new InvestigationResponse(answer, "high", referencedIds, followUps);
    }

    private List<Long> findReferencedEventIds(String question, List<SecurityEvent> events) {
        String q = question.toLowerCase();
        return events.stream()
                .filter(e -> {
                    String desc = e.getDescription().toLowerCase();
                    String loc = e.getLocation().toLowerCase();
                    if (q.contains("block c") && e.getZone() != null && e.getZone().contains("Block-C")) return true;
                    if (q.contains("fence") && e.getEventType() == EventType.FENCE_ALERT) return true;
                    if (q.contains("drone") && e.getEventType() == EventType.DRONE_OBSERVATION) return true;
                    if (q.contains("badge") && (e.getEventType() == EventType.BADGE_FAILURE || e.getEventType() == EventType.BADGE_SUCCESS)) return true;
                    if (q.contains("vehicle") && e.getEventType() == EventType.VEHICLE_DETECTION) return true;
                    return false;
                })
                .map(SecurityEvent::getId)
                .toList();
    }

    private List<String> suggestFollowUps(String question) {
        String q = question.toLowerCase();
        List<String> suggestions = new ArrayList<>();

        if (q.contains("block c") || q.contains("storage")) {
            suggestions.add("Who owns vehicle RDG-4471?");
            suggestions.add("What did the drone find at Block C?");
            suggestions.add("Should this be escalated?");
        } else if (q.contains("fence") || q.contains("gate 3")) {
            suggestions.add("Could the fence alert be related to the Block C incident?");
            suggestions.add("What were the wind conditions?");
        } else if (q.contains("drone")) {
            suggestions.add("Did the drone check Block C after the vehicle left?");
            suggestions.add("How many reactive dispatches happened?");
        } else {
            suggestions.add("What happened at Block C?");
            suggestions.add("What did the drones check overnight?");
            suggestions.add("What should go in the morning briefing?");
        }

        return suggestions;
    }
}
