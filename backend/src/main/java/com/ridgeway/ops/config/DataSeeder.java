package com.ridgeway.ops.config;

import com.ridgeway.ops.model.*;
import com.ridgeway.ops.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final SecurityEventRepository eventRepo;
    private final DronePatrolRepository droneRepo;
    private final IncidentRepository incidentRepo;

    @Override
    public void run(String... args) {
        log.info("Seeding overnight event data for Ridgeway Site...");

        LocalDate nightDate = LocalDate.of(2026, 4, 16);
        LocalDate morningDate = LocalDate.of(2026, 4, 17);

        // --- EVENTS ---

        SecurityEvent e1 = eventRepo.save(SecurityEvent.builder()
            .eventType(EventType.DRONE_OBSERVATION)
            .timestamp(LocalDateTime.of(nightDate, LocalTime.of(23, 15)))
            .location("North Perimeter")
            .zone("Perimeter-North")
            .description("Routine drone patrol began. North perimeter sweep. All clear.")
            .severity(Severity.INFO)
            .source("Drone-Alpha")
            .entityId("PATROL-NP-2315")
            .build());

        SecurityEvent e2 = eventRepo.save(SecurityEvent.builder()
            .eventType(EventType.BADGE_SUCCESS)
            .timestamp(LocalDateTime.of(morningDate, LocalTime.of(0, 30)))
            .location("Gate 5")
            .zone("Gate-5")
            .description("Badge swipe successful. Maintenance worker ID MW-1124 (Ravi Shankar) entered via Gate 5. On overnight schedule.")
            .severity(Severity.INFO)
            .source("Access-Control")
            .entityId("MW-1124")
            .build());

        SecurityEvent e3 = eventRepo.save(SecurityEvent.builder()
            .eventType(EventType.FENCE_ALERT)
            .timestamp(LocalDateTime.of(morningDate, LocalTime.of(1, 47)))
            .location("Gate 3 - East Fence Section B")
            .zone("Block-C")
            .description("Fence vibration sensor triggered on east perimeter near Gate 3, Block C boundary. Duration: 4 seconds. Pattern: irregular, non-continuous.")
            .rawData("{\"sensor_id\":\"FV-0312\",\"amplitude\":0.7,\"duration_ms\":4200,\"pattern\":\"irregular\",\"wind_speed_kph\":22}")
            .severity(Severity.MEDIUM)
            .source("Perimeter-Sensors")
            .entityId("FV-0312")
            .build());

        SecurityEvent e4 = eventRepo.save(SecurityEvent.builder()
            .eventType(EventType.DRONE_OBSERVATION)
            .timestamp(LocalDateTime.of(morningDate, LocalTime.of(1, 52)))
            .location("Gate 3 - Block C Perimeter")
            .zone("Block-C")
            .description("Drone Alpha redirected to Gate 3 area in response to fence alert. Thermal and visual sweep completed. No person detected. Fence intact. Wind conditions: 22 km/h gusting to 30 km/h. Vegetation movement observed near sensor FV-0312.")
            .rawData("{\"drone_id\":\"Alpha\",\"mode\":\"reactive\",\"thermal_contacts\":0,\"visual_anomalies\":\"vegetation_movement\",\"fence_integrity\":\"intact\"}")
            .severity(Severity.LOW)
            .source("Drone-Alpha")
            .entityId("PATROL-REACTIVE-0152")
            .build());

        SecurityEvent e5 = eventRepo.save(SecurityEvent.builder()
            .eventType(EventType.VEHICLE_DETECTION)
            .timestamp(LocalDateTime.of(morningDate, LocalTime.of(2, 12)))
            .location("Internal Road C-7, near Block C Storage Yard")
            .zone("Block-C")
            .description("Vehicle detected on internal road C-7 approaching restricted storage yard. Plate: RDG-4471. Vehicle type: contractor pickup truck (white Ford Ranger). Speed: 15 km/h.")
            .rawData("{\"plate\":\"RDG-4471\",\"vehicle_type\":\"pickup\",\"color\":\"white\",\"make\":\"Ford Ranger\",\"speed_kph\":15,\"camera_id\":\"CAM-C7-02\"}")
            .severity(Severity.HIGH)
            .source("ANPR-Camera")
            .entityId("RDG-4471")
            .build());

        SecurityEvent e6 = eventRepo.save(SecurityEvent.builder()
            .eventType(EventType.VEHICLE_DETECTION)
            .timestamp(LocalDateTime.of(morningDate, LocalTime.of(2, 15)))
            .location("Block C Storage Yard - Parking Area")
            .zone("Block-C")
            .description("Vehicle RDG-4471 stopped at Block C storage yard parking area. Vehicle registered to Meridian Contractors Ltd. Not listed on overnight work schedule. Last authorized entry: April 14, day shift.")
            .rawData("{\"plate\":\"RDG-4471\",\"status\":\"stationary\",\"registered_to\":\"Meridian Contractors Ltd\",\"overnight_scheduled\":false,\"last_authorized\":\"2026-04-14T08:30\"}")
            .severity(Severity.HIGH)
            .source("ANPR-Camera")
            .entityId("RDG-4471")
            .build());

        SecurityEvent e7 = eventRepo.save(SecurityEvent.builder()
            .eventType(EventType.BADGE_FAILURE)
            .timestamp(LocalDateTime.of(morningDate, LocalTime.of(2, 22)))
            .location("Block C Storage - Access Point SP-3")
            .zone("Block-C")
            .description("Badge swipe FAILED at Block C storage access point SP-3. Badge ID: MC-0847 (Arjun Mehta, Meridian Contractors). Reason: credential expired (expired 2026-04-15). Attempt 1 of 3.")
            .rawData("{\"badge_id\":\"MC-0847\",\"holder\":\"Arjun Mehta\",\"company\":\"Meridian Contractors\",\"access_point\":\"SP-3\",\"failure_reason\":\"credential_expired\",\"expiry_date\":\"2026-04-15\",\"attempt\":1}")
            .severity(Severity.HIGH)
            .source("Access-Control")
            .entityId("MC-0847")
            .build());

        SecurityEvent e8 = eventRepo.save(SecurityEvent.builder()
            .eventType(EventType.BADGE_FAILURE)
            .timestamp(LocalDateTime.of(morningDate, LocalTime.of(2, 28)))
            .location("Block C Storage - Access Point SP-3")
            .zone("Block-C")
            .description("Badge swipe FAILED at Block C storage access point SP-3. Badge ID: MC-0847 (Arjun Mehta). Same expired credential. Attempt 2 of 3.")
            .rawData("{\"badge_id\":\"MC-0847\",\"holder\":\"Arjun Mehta\",\"access_point\":\"SP-3\",\"failure_reason\":\"credential_expired\",\"attempt\":2}")
            .severity(Severity.HIGH)
            .source("Access-Control")
            .entityId("MC-0847")
            .build());

        SecurityEvent e9 = eventRepo.save(SecurityEvent.builder()
            .eventType(EventType.BADGE_FAILURE)
            .timestamp(LocalDateTime.of(morningDate, LocalTime.of(2, 31)))
            .location("Block C Storage - Access Point SP-3")
            .zone("Block-C")
            .description("Badge swipe FAILED at Block C storage access point SP-3. Badge ID: MC-0847 (Arjun Mehta). Third attempt with expired credential. Access point now in lockout mode for this badge.")
            .rawData("{\"badge_id\":\"MC-0847\",\"holder\":\"Arjun Mehta\",\"access_point\":\"SP-3\",\"failure_reason\":\"credential_expired\",\"attempt\":3,\"lockout_triggered\":true}")
            .severity(Severity.HIGH)
            .source("Access-Control")
            .entityId("MC-0847")
            .build());

        SecurityEvent e10 = eventRepo.save(SecurityEvent.builder()
            .eventType(EventType.VEHICLE_DETECTION)
            .timestamp(LocalDateTime.of(morningDate, LocalTime.of(2, 38)))
            .location("South Access Road, leaving Block C")
            .zone("Block-C")
            .description("Vehicle RDG-4471 departed Block C area via south access road. Speed: 25 km/h. Direction: toward main gate.")
            .rawData("{\"plate\":\"RDG-4471\",\"direction\":\"outbound\",\"speed_kph\":25,\"camera_id\":\"CAM-SA-01\"}")
            .severity(Severity.MEDIUM)
            .source("ANPR-Camera")
            .entityId("RDG-4471")
            .build());

        SecurityEvent e11 = eventRepo.save(SecurityEvent.builder()
            .eventType(EventType.DRONE_OBSERVATION)
            .timestamp(LocalDateTime.of(morningDate, LocalTime.of(3, 15)))
            .location("Block C - Full Area Sweep")
            .zone("Block-C")
            .description("Scheduled drone patrol covered Block C area. Visual and thermal sweep. No personnel detected. No vehicles present. Storage yard gates secure and locked. No signs of forced entry or tampering.")
            .rawData("{\"drone_id\":\"Alpha\",\"mode\":\"scheduled\",\"thermal_contacts\":0,\"vehicles_detected\":0,\"gate_status\":\"secure\",\"tamper_signs\":\"none\"}")
            .severity(Severity.INFO)
            .source("Drone-Alpha")
            .entityId("PATROL-BC-0315")
            .build());

        SecurityEvent e12 = eventRepo.save(SecurityEvent.builder()
            .eventType(EventType.MOTION_SENSOR)
            .timestamp(LocalDateTime.of(morningDate, LocalTime.of(3, 45)))
            .location("East Fence - Sector 7")
            .zone("Perimeter-East")
            .description("Motion sensor triggered near east fence, Sector 7. Single trigger, no repeat. Thermal signature consistent with small animal (estimated 5-15 kg). No correlated sensor activations.")
            .rawData("{\"sensor_id\":\"MS-E7-04\",\"trigger_count\":1,\"thermal_mass\":\"small\",\"estimated_weight_kg\":\"5-15\",\"correlated_sensors\":0}")
            .severity(Severity.LOW)
            .source("Perimeter-Sensors")
            .entityId("MS-E7-04")
            .build());

        SecurityEvent e13 = eventRepo.save(SecurityEvent.builder()
            .eventType(EventType.DRONE_OBSERVATION)
            .timestamp(LocalDateTime.of(morningDate, LocalTime.of(4, 20)))
            .location("Full Perimeter")
            .zone("Perimeter-All")
            .description("Routine drone patrol completed full perimeter sweep. All sectors clear. Fence integrity confirmed. No anomalies detected.")
            .severity(Severity.INFO)
            .source("Drone-Beta")
            .entityId("PATROL-FP-0420")
            .build());

        SecurityEvent e14 = eventRepo.save(SecurityEvent.builder()
            .eventType(EventType.SHIFT_CHANGE)
            .timestamp(LocalDateTime.of(morningDate, LocalTime.of(5, 0)))
            .location("Main Gate, Gate 2, Gate 5")
            .zone("Gates-All")
            .description("Morning shift change badge swipes began. 12 authorized personnel processed through main gate, Gate 2, and Gate 5. All credentials valid.")
            .severity(Severity.INFO)
            .source("Access-Control")
            .entityId("SHIFT-AM-0500")
            .build());

        SecurityEvent e15 = eventRepo.save(SecurityEvent.builder()
            .eventType(EventType.SUPERVISOR_NOTE)
            .timestamp(LocalDateTime.of(morningDate, LocalTime.of(5, 48)))
            .location("Ops Room")
            .zone("Admin")
            .description("Night supervisor Raghav logged handover note: 'Please check Block C before leadership asks.' No additional detail provided.")
            .severity(Severity.MEDIUM)
            .source("Manual-Log")
            .entityId("RAGHAV-NOTE")
            .build());

        // --- DRONE PATROLS ---

        droneRepo.save(DronePatrol.builder()
            .patrolId("PATROL-NP-2315")
            .startTime(LocalDateTime.of(nightDate, LocalTime.of(23, 15)))
            .endTime(LocalDateTime.of(nightDate, LocalTime.of(23, 55)))
            .route("North perimeter: Gate 1 → Sector 1 → Sector 2 → Sector 3 → Gate 2")
            .zones("Perimeter-North")
            .observations("Standard sweep. All clear. Light wind from west.")
            .findings("No anomalies.")
            .reactive(false)
            .build());

        droneRepo.save(DronePatrol.builder()
            .patrolId("PATROL-REACTIVE-0152")
            .startTime(LocalDateTime.of(morningDate, LocalTime.of(1, 52)))
            .endTime(LocalDateTime.of(morningDate, LocalTime.of(2, 5)))
            .route("Direct to Gate 3 east fence → Block C perimeter sweep")
            .zones("Block-C, Perimeter-East")
            .observations("Dispatched in response to fence alert FV-0312. Thermal scan: no human signatures. Visual: fence intact, vegetation movement near sensor. Wind 22 km/h gusting 30 km/h.")
            .findings("Fence alert likely wind-induced. No intrusion evidence. Vegetation contact with sensor probable cause.")
            .reactive(true)
            .triggerEventDescription("Fence vibration alert at Gate 3 east fence")
            .build());

        droneRepo.save(DronePatrol.builder()
            .patrolId("PATROL-BC-0315")
            .startTime(LocalDateTime.of(morningDate, LocalTime.of(3, 15)))
            .endTime(LocalDateTime.of(morningDate, LocalTime.of(3, 40)))
            .route("Block C full sweep: Storage Yard → Access Points → Internal Roads → Perimeter")
            .zones("Block-C")
            .observations("Scheduled patrol. No vehicles detected in Block C area. Storage yard gates: locked and secure. No signs of forced entry. Access point SP-3 door closed and locked. Thermal: no human signatures.")
            .findings("Block C area clear. No evidence of ongoing unauthorized activity. Vehicle from earlier badge-failure period has departed.")
            .reactive(false)
            .build());

        droneRepo.save(DronePatrol.builder()
            .patrolId("PATROL-FP-0420")
            .startTime(LocalDateTime.of(morningDate, LocalTime.of(4, 20)))
            .endTime(LocalDateTime.of(morningDate, LocalTime.of(5, 0)))
            .route("Full perimeter: Gate 1 → North → East → South → West → Gate 1")
            .zones("Perimeter-All")
            .observations("Complete perimeter patrol. All fence sections intact. No unauthorized vehicles. East Sector 7 — small thermal signature (likely animal, matches earlier motion alert).")
            .findings("All clear. Sector 7 motion alert corroborated as likely wildlife.")
            .reactive(false)
            .build());

        // --- INCIDENTS (pre-correlated) ---

        Incident incident1 = incidentRepo.save(Incident.builder()
            .title("Block C Unauthorized Access Attempt")
            .status(IncidentStatus.OPEN)
            .severity(Severity.HIGH)
            .zone("Block-C")
            .events(List.of(e5, e6, e7, e8, e9, e10))
            .summary("Contractor vehicle (RDG-4471, Meridian Contractors) entered Block C area at 02:12 without overnight authorization. " +
                     "Driver attempted to access storage yard via access point SP-3 using an expired badge (MC-0847, Arjun Mehta) three times between 02:22 and 02:31. " +
                     "All attempts failed. Vehicle departed at 02:38. Subsequent drone patrol at 03:15 confirmed area clear, no entry was gained, and storage yard remained secure.")
            .aiAnalysis("This incident shows a clear pattern of unauthorized after-hours access attempt. Key concerns:\n\n" +
                       "1. UNAUTHORIZED PRESENCE: Vehicle RDG-4471 (Meridian Contractors) was not on the overnight work schedule. Last authorized visit was April 14.\n" +
                       "2. REPEATED ACCESS ATTEMPTS: Three badge swipes with an expired credential suggest deliberate intent to enter the storage area, not a casual mistake.\n" +
                       "3. TIMING: The 2 AM timeframe is unusual — deep into night shift, minimal oversight.\n" +
                       "4. DEPARTED WITHOUT REPORTING: After failing to gain access, the individual left without contacting the ops room or night supervisor.\n\n" +
                       "MITIGATING FACTORS:\n" +
                       "- No forced entry was attempted.\n" +
                       "- Drone confirmed storage yard secure after the incident.\n" +
                       "- Could be a contractor who forgot their badge expired and came for a legitimate (if unauthorized) after-hours pickup.\n\n" +
                       "ASSESSMENT: This requires follow-up. The pattern is suspicious enough to escalate, but not an active threat. Storage was not breached.")
            .recommendation("ESCALATE to site security lead. Contact Meridian Contractors to identify driver of RDG-4471 and reason for visit. " +
                           "Verify Arjun Mehta's current credential status. Review Block C storage inventory for any discrepancies. " +
                           "Consider adding RDG-4471 to watchlist for after-hours alerts.")
            .droneFindings("Drone patrol at 03:15 confirmed Block C area clear. No vehicles present. Storage yard gates locked and secure. No signs of forced entry or tampering.")
            .needsFollowUp(true)
            .escalated(true)
            .build());

        Incident incident2 = incidentRepo.save(Incident.builder()
            .title("Gate 3 Fence Vibration Alert")
            .status(IncidentStatus.RESOLVED)
            .severity(Severity.LOW)
            .zone("Block-C")
            .events(List.of(e3, e4))
            .summary("Fence vibration sensor FV-0312 triggered near Gate 3 at 01:47. Reactive drone dispatched within 5 minutes. " +
                     "No person or vehicle detected. Wind conditions (22 km/h, gusting to 30 km/h) and vegetation contact identified as probable cause.")
            .aiAnalysis("This is almost certainly a wind-induced false alarm. The evidence is clear:\n\n" +
                       "1. Wind speed of 22 km/h with gusts to 30 km/h is above the typical threshold for fence vibration sensors.\n" +
                       "2. Drone thermal scan found zero human signatures.\n" +
                       "3. Vegetation movement was observed near the sensor.\n" +
                       "4. Fence integrity was confirmed intact.\n\n" +
                       "NOTE: While this alert is harmless on its own, it occurred 25 minutes before the Block C vehicle/badge incident. " +
                       "There is no evidence linking them, but the temporal and geographic proximity is worth noting. " +
                       "If the Block C incident turns out to be more serious than it appears, this fence alert should be re-examined.")
            .recommendation("No immediate action needed. Mark as resolved (wind-related). Consider calibrating sensor FV-0312 for higher wind tolerance to reduce false alarms.")
            .droneFindings("Reactive drone patrol: No intrusion evidence. Fence intact. Vegetation movement near sensor. Wind conditions sufficient to trigger alert.")
            .needsFollowUp(false)
            .escalated(false)
            .build());

        Incident incident3 = incidentRepo.save(Incident.builder()
            .title("East Fence Sector 7 Motion Detection")
            .status(IncidentStatus.DISMISSED)
            .severity(Severity.LOW)
            .zone("Perimeter-East")
            .events(List.of(e12))
            .summary("Single motion sensor trigger at east fence Sector 7 at 03:45. Thermal signature consistent with small animal (5-15 kg). " +
                     "No correlated sensor activations. Later drone patrol confirmed likely wildlife.")
            .aiAnalysis("Noise. Single trigger, small thermal mass, no correlated events. " +
                       "The perimeter drone patrol at 04:20 observed a matching small thermal signature in Sector 7, confirming wildlife. " +
                       "No security concern.")
            .recommendation("No action required. Dismiss as wildlife trigger.")
            .droneFindings("Full perimeter patrol at 04:20 observed small thermal signature in Sector 7 consistent with animal. All clear.")
            .needsFollowUp(false)
            .escalated(false)
            .build());

        log.info("Seeded {} events, {} drone patrols, {} incidents",
                eventRepo.count(), droneRepo.count(), incidentRepo.count());
    }
}
