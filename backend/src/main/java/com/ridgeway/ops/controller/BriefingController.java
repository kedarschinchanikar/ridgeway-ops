package com.ridgeway.ops.controller;

import com.ridgeway.ops.dto.BriefingResponse;
import com.ridgeway.ops.service.BriefingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/briefing")
@RequiredArgsConstructor
public class BriefingController {

    private final BriefingService briefingService;

    @GetMapping
    public ResponseEntity<BriefingResponse> getMorningBriefing() {
        return ResponseEntity.ok(briefingService.generateMorningBriefing());
    }
}
