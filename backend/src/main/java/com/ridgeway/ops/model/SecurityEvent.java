package com.ridgeway.ops.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "security_events")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SecurityEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EventType eventType;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    @Column(nullable = false)
    private String location;

    private String zone;

    @Column(length = 1000)
    private String description;

    @Column(length = 2000)
    private String rawData;

    @Enumerated(EnumType.STRING)
    private Severity severity;

    private boolean acknowledged;

    private String source;

    private String entityId;
}
