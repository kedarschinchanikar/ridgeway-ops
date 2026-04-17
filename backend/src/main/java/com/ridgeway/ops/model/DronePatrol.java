package com.ridgeway.ops.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "drone_patrols")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DronePatrol {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String patrolId;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private String route;

    private String zones;

    @Column(length = 2000)
    private String observations;

    @Column(length = 1000)
    private String findings;

    private boolean reactive;

    private String triggerEventDescription;
}
