package com.ridgeway.ops.controller;

import com.ridgeway.ops.dto.InvestigationRequest;
import com.ridgeway.ops.dto.InvestigationResponse;
import com.ridgeway.ops.service.InvestigationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/investigate")
@RequiredArgsConstructor
public class InvestigationController {

    private final InvestigationService investigationService;

    @PostMapping
    public ResponseEntity<InvestigationResponse> investigate(@RequestBody InvestigationRequest request) {
        if (request.question() == null || request.question().isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(investigationService.investigate(request.question()));
    }
}
