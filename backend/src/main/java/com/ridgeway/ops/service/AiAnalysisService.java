package com.ridgeway.ops.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ridgeway.ops.model.Incident;
import com.ridgeway.ops.model.SecurityEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class AiAnalysisService {

    private final WebClient webClient;
    private final ObjectMapper objectMapper;
    private final boolean demoMode;
    private final String model;

    public AiAnalysisService(
            @Value("${openai.api-key:}") String apiKey,
            @Value("${openai.base-url:https://api.openai.com/v1}") String baseUrl,
            @Value("${openai.model:gpt-4o}") String model,
            @Value("${ridgeway.demo-mode:true}") boolean demoMode,
            ObjectMapper objectMapper) {

        this.objectMapper = objectMapper;
        this.model = model;
        this.demoMode = demoMode || apiKey == null || apiKey.isBlank();

        if (!this.demoMode) {
            this.webClient = WebClient.builder()
                    .baseUrl(baseUrl)
                    .defaultHeader("Authorization", "Bearer " + apiKey)
                    .defaultHeader("Content-Type", "application/json")
                    .build();
            log.info("AI Analysis Service initialized with live OpenAI connection (model: {})", model);
        } else {
            this.webClient = null;
            log.info("AI Analysis Service running in DEMO mode (pre-computed analysis)");
        }
    }

    public String analyzeIncident(Incident incident) {
        if (demoMode) {
            return incident.getAiAnalysis() != null ? incident.getAiAnalysis() : generateDemoAnalysis(incident);
        }
        return callOpenAi(buildIncidentAnalysisPrompt(incident));
    }

    public String generateExecutiveSummary(List<Incident> incidents, List<SecurityEvent> allEvents) {
        if (demoMode) {
            return generateDemoExecutiveSummary(incidents, allEvents);
        }
        return callOpenAi(buildExecutiveSummaryPrompt(incidents, allEvents));
    }

    public String answerInvestigationQuestion(String question, List<SecurityEvent> events, List<Incident> incidents) {
        if (demoMode) {
            return generateDemoAnswer(question, events, incidents);
        }
        return callOpenAi(buildInvestigationPrompt(question, events, incidents));
    }

    private String callOpenAi(String prompt) {
        try {
            Map<String, Object> request = Map.of(
                "model", model,
                "messages", List.of(
                    Map.of("role", "system", "content", "You are a security operations analyst for Ridgeway Site, an industrial facility. " +
                            "You analyze overnight security events and provide clear, actionable assessments. " +
                            "Be direct. State what happened, what matters, and what needs action. Surface uncertainty clearly."),
                    Map.of("role", "user", "content", prompt)
                ),
                "temperature", 0.3,
                "max_tokens", 2000
            );

            String response = webClient.post()
                    .uri("/chat/completions")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            JsonNode root = objectMapper.readTree(response);
            return root.path("choices").get(0).path("message").path("content").asText();
        } catch (Exception e) {
            log.error("OpenAI call failed, falling back to demo mode", e);
            return "[AI analysis unavailable — OpenAI call failed: " + e.getMessage() + "]";
        }
    }

    private String buildIncidentAnalysisPrompt(Incident incident) {
        StringBuilder sb = new StringBuilder();
        sb.append("Analyze this security incident at Ridgeway Site:\n\n");
        sb.append("Title: ").append(incident.getTitle()).append("\n");
        sb.append("Zone: ").append(incident.getZone()).append("\n");
        sb.append("Events:\n");
        for (SecurityEvent e : incident.getEvents()) {
            sb.append("  - [").append(e.getTimestamp()).append("] ")
              .append(e.getEventType()).append(" at ").append(e.getLocation())
              .append(": ").append(e.getDescription()).append("\n");
        }
        sb.append("\nProvide: 1) What happened 2) Risk assessment 3) Whether this needs escalation 4) Recommended actions");
        return sb.toString();
    }

    private String buildExecutiveSummaryPrompt(List<Incident> incidents, List<SecurityEvent> allEvents) {
        StringBuilder sb = new StringBuilder();
        sb.append("Generate a morning briefing executive summary for the operations lead.\n\n");
        sb.append("Overnight period: April 16-17, 2026 (22:00-06:00)\n");
        sb.append("Total events: ").append(allEvents.size()).append("\n");
        sb.append("Incidents identified: ").append(incidents.size()).append("\n\n");
        for (Incident i : incidents) {
            sb.append("INCIDENT: ").append(i.getTitle())
              .append(" [").append(i.getSeverity()).append("] — ").append(i.getSummary()).append("\n\n");
        }
        sb.append("Write a concise 3-4 paragraph executive summary covering: what happened, what matters, what needs immediate attention.");
        return sb.toString();
    }

    private String buildInvestigationPrompt(String question, List<SecurityEvent> events, List<Incident> incidents) {
        StringBuilder sb = new StringBuilder();
        sb.append("The operations lead is investigating last night's events and asks: \"").append(question).append("\"\n\n");
        sb.append("CONTEXT — All overnight events:\n");
        for (SecurityEvent e : events) {
            sb.append("[").append(e.getTimestamp()).append("] ").append(e.getEventType())
              .append(" at ").append(e.getLocation()).append(": ").append(e.getDescription()).append("\n");
        }
        sb.append("\nINCIDENTS:\n");
        for (Incident i : incidents) {
            sb.append("- ").append(i.getTitle()).append(" [").append(i.getSeverity())
              .append("]: ").append(i.getSummary()).append("\n");
        }
        sb.append("\nAnswer the question directly based on the data. If uncertain, say so. Suggest follow-up questions if relevant.");
        return sb.toString();
    }

    // --- DEMO MODE RESPONSES ---

    private String generateDemoAnalysis(Incident incident) {
        return "Analysis based on " + incident.getEvents().size() + " correlated events in " + incident.getZone() + ". " +
               "Severity: " + incident.getSeverity() + ". Review recommended.";
    }

    private String generateDemoExecutiveSummary(List<Incident> incidents, List<SecurityEvent> allEvents) {
        long highSeverity = incidents.stream().filter(i -> i.getSeverity() == com.ridgeway.ops.model.Severity.HIGH).count();
        long escalations = incidents.stream().filter(Incident::isEscalated).count();

        return "RIDGEWAY SITE — OVERNIGHT SUMMARY (April 16-17, 2026)\n\n" +
               "The overnight period recorded " + allEvents.size() + " security events, which the system has correlated into " +
               incidents.size() + " distinct incidents. Of these, " + highSeverity + " require attention and " + escalations + " have been flagged for escalation.\n\n" +
               "The primary concern is an unauthorized access attempt at Block C storage yard. A contractor vehicle (RDG-4471, Meridian Contractors) " +
               "arrived at 02:12 without overnight authorization. The driver made three failed attempts to badge into the storage facility using an expired credential " +
               "(badge MC-0847, Arjun Mehta). No entry was gained. The vehicle departed at 02:38. A drone patrol at 03:15 confirmed the area was secure with no signs of forced entry.\n\n" +
               "Two other incidents were logged: a wind-induced fence alert near Gate 3 (resolved — drone confirmed, high wind conditions) and a wildlife-triggered motion sensor " +
               "at east Sector 7 (dismissed). Both are noise.\n\n" +
               "BOTTOM LINE: One incident needs your attention. Block C storage was not breached, but someone tried. " +
               "Meridian Contractors should be contacted to explain why their vehicle and a badge-holder were on site after hours. " +
               "Night supervisor Raghav flagged Block C in his handover note — he noticed but didn't have time to investigate. " +
               "Everything else was routine or weather-related.";
    }

    private String generateDemoAnswer(String question, List<SecurityEvent> events, List<Incident> incidents) {
        String q = question.toLowerCase();

        if (q.contains("block c") || q.contains("storage") || q.contains("what happened")) {
            return "Between 02:12 and 02:38, a contractor vehicle (plate RDG-4471, Meridian Contractors) entered the Block C area " +
                   "without overnight authorization. The driver — likely Arjun Mehta based on badge MC-0847 — attempted to access " +
                   "the storage yard three times using an expired credential. All attempts were rejected. The vehicle left via the south " +
                   "access road at 02:38.\n\n" +
                   "The drone patrol at 03:15 confirmed the storage yard was secure: gates locked, no forced entry, no personnel present.\n\n" +
                   "This was an unsuccessful unauthorized access attempt. Storage was not breached, but the intent to enter is clear.";
        }

        if (q.contains("fence") || q.contains("gate 3") || q.contains("wind")) {
            return "The fence alert at Gate 3 (01:47) was almost certainly wind-induced. At the time, wind was 22 km/h gusting " +
                   "to 30 km/h. A reactive drone dispatch found no person, intact fencing, and vegetation movement near the sensor.\n\n" +
                   "Timing note: this occurred 25 minutes before the Block C vehicle arrived. There's no evidence linking them, " +
                   "but if the Block C situation escalates, it may be worth checking whether someone tested the perimeter first.";
        }

        if (q.contains("drone") || q.contains("patrol")) {
            return "Four drone patrols ran overnight:\n\n" +
                   "1. 23:15 — Routine north perimeter sweep. All clear.\n" +
                   "2. 01:52 — REACTIVE dispatch to Gate 3 fence alert. No intrusion found. Wind/vegetation cause confirmed.\n" +
                   "3. 03:15 — Scheduled Block C sweep. Area clear. Storage secure. No vehicles. This was ~40 minutes after the unauthorized vehicle left.\n" +
                   "4. 04:20 — Full perimeter sweep. All clear. Confirmed Sector 7 motion was wildlife.\n\n" +
                   "The drone coverage was good. The reactive dispatch to the fence alert was timely. The Block C patrol confirmed " +
                   "no ongoing threat, though it ran after the vehicle had already departed.";
        }

        if (q.contains("vehicle") || q.contains("rdg") || q.contains("4471") || q.contains("contractor") || q.contains("meridian")) {
            return "Vehicle RDG-4471 is a white Ford Ranger registered to Meridian Contractors Ltd.\n\n" +
                   "- Detected on internal road C-7 at 02:12, heading toward Block C storage.\n" +
                   "- Stopped at the storage yard parking area at 02:15.\n" +
                   "- Not on the overnight work schedule. Last authorized entry was April 14, day shift.\n" +
                   "- After three failed badge attempts (02:22-02:31), departed via south access road at 02:38.\n\n" +
                   "Next step: Contact Meridian Contractors to identify who was driving and why they were on site after hours.";
        }

        if (q.contains("badge") || q.contains("arjun") || q.contains("mehta") || q.contains("mc-0847")) {
            return "Badge MC-0847 belongs to Arjun Mehta, employed by Meridian Contractors Ltd.\n\n" +
                   "- The badge expired on April 15, 2026 (two days ago).\n" +
                   "- It was used three times at Block C storage access point SP-3 between 02:22 and 02:31.\n" +
                   "- All three attempts were rejected (reason: credential expired).\n" +
                   "- After the third attempt, the access point triggered a lockout for this badge.\n\n" +
                   "Questions to resolve: Did Arjun know his badge was expired? Was there a legitimate work reason? " +
                   "Was it definitely Arjun, or could someone else have had his badge?";
        }

        if (q.contains("escalat") || q.contains("brief") || q.contains("leadership") || q.contains("nisha")) {
            return "For the morning briefing with Nisha, I'd recommend leading with:\n\n" +
                   "1. ONE THING THAT MATTERS: Block C unauthorized access attempt. Not breached, but someone tried.\n" +
                   "2. WHAT'S BEING DONE: Meridian Contractors being contacted. Badge holder identified. Drone confirmed area secure.\n" +
                   "3. WHAT'S NOISE: Fence alert (wind), motion sensor (wildlife). Both confirmed by drone.\n" +
                   "4. OPEN QUESTION: Why was this contractor on site at 2 AM with an expired badge?\n\n" +
                   "The story is straightforward: one real incident, properly detected, access denied by the system, confirmed secure by drone. " +
                   "The gap is we don't yet know the 'why' behind the visit.";
        }

        if (q.contains("raghav") || q.contains("note") || q.contains("supervisor")) {
            return "Night supervisor Raghav left a handover note at 05:48: 'Please check Block C before leadership asks.'\n\n" +
                   "He likely noticed the Block C badge failure alerts and/or the vehicle detection but didn't have time to " +
                   "fully investigate before shift end. The note confirms he was aware something happened in Block C " +
                   "but couldn't resolve it on his shift.\n\n" +
                   "Raghav did not leave additional detail about what specifically concerned him or whether he took any action.";
        }

        if (q.contains("follow") || q.contains("action") || q.contains("next") || q.contains("todo")) {
            return "Outstanding follow-up actions:\n\n" +
                   "1. HIGH: Contact Meridian Contractors — identify driver of RDG-4471, reason for overnight visit.\n" +
                   "2. HIGH: Verify Arjun Mehta's employment status and why badge MC-0847 expired without renewal.\n" +
                   "3. MEDIUM: Review Block C storage inventory for any discrepancies.\n" +
                   "4. MEDIUM: Consider adding RDG-4471 to after-hours vehicle watchlist.\n" +
                   "5. LOW: Recalibrate fence sensor FV-0312 for wind tolerance (reduce false alarms).\n\n" +
                   "Items 1 and 2 should be resolved before the 8 AM briefing if possible.";
        }

        // Generic fallback
        return "Based on last night's data (" + events.size() + " events, " + incidents.size() + " incidents), " +
               "the key focus is the Block C unauthorized access attempt. A contractor vehicle arrived around 02:12, " +
               "someone tried to badge into storage three times with an expired credential, and left after failing. " +
               "Drone confirmed the area secure afterward.\n\n" +
               "Could you be more specific about what aspect you'd like to explore? I can help with:\n" +
               "- Details about the vehicle or badge holder\n" +
               "- Drone patrol coverage\n" +
               "- The fence alert near Gate 3\n" +
               "- Escalation recommendations for the morning briefing\n" +
               "- Outstanding follow-up actions";
    }
}
