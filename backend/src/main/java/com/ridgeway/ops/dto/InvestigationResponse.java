package com.ridgeway.ops.dto;

import java.time.LocalDateTime;
import java.util.List;

public record InvestigationResponse(
    String answer,
    String confidence,
    List<Long> referencedEventIds,
    List<String> suggestedFollowUps
) {}
