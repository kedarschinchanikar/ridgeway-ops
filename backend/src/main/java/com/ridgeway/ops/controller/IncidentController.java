package com.ridgeway.ops.controller;

import com.ridgeway.ops.model.Incident;
import com.ridgeway.ops.model.IncidentStatus;
import com.ridgeway.ops.repository.IncidentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/incidents")
@RequiredArgsConstructor
public class IncidentController {

    private final IncidentRepository incidentRepo;

    @GetMapping
    public ResponseEntity<List<Incident>> getAllIncidents() {
        return ResponseEntity.ok(incidentRepo.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Incident> getIncident(@PathVariable Long id) {
        return incidentRepo.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<Incident> updateStatus(@PathVariable Long id, @RequestBody StatusUpdate update) {
        return incidentRepo.findById(id)
                .map(incident -> {
                    incident.setStatus(update.status());
                    return ResponseEntity.ok(incidentRepo.save(incident));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/{id}/escalate")
    public ResponseEntity<Incident> escalate(@PathVariable Long id) {
        return incidentRepo.findById(id)
                .map(incident -> {
                    incident.setEscalated(true);
                    incident.setStatus(IncidentStatus.ESCALATED);
                    return ResponseEntity.ok(incidentRepo.save(incident));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    record StatusUpdate(IncidentStatus status) {}
}
