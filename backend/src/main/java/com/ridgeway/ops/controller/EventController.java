package com.ridgeway.ops.controller;

import com.ridgeway.ops.dto.TimelineResponse;
import com.ridgeway.ops.model.SecurityEvent;
import com.ridgeway.ops.repository.SecurityEventRepository;
import com.ridgeway.ops.service.TimelineService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
public class EventController {

    private final SecurityEventRepository eventRepo;
    private final TimelineService timelineService;

    @GetMapping
    public ResponseEntity<List<SecurityEvent>> getAllEvents() {
        return ResponseEntity.ok(eventRepo.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<SecurityEvent> getEvent(@PathVariable Long id) {
        return eventRepo.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/timeline")
    public ResponseEntity<TimelineResponse> getTimeline() {
        return ResponseEntity.ok(timelineService.getOvernightTimeline());
    }
}
