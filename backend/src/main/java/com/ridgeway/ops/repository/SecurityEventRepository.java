package com.ridgeway.ops.repository;

import com.ridgeway.ops.model.EventType;
import com.ridgeway.ops.model.SecurityEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface SecurityEventRepository extends JpaRepository<SecurityEvent, Long> {

    List<SecurityEvent> findByTimestampBetweenOrderByTimestampAsc(LocalDateTime start, LocalDateTime end);

    List<SecurityEvent> findByZoneAndTimestampBetween(String zone, LocalDateTime start, LocalDateTime end);

    List<SecurityEvent> findByEventTypeAndTimestampBetween(EventType type, LocalDateTime start, LocalDateTime end);

    List<SecurityEvent> findByZone(String zone);

    @Query("SELECT e FROM SecurityEvent e WHERE e.timestamp BETWEEN :start AND :end AND e.zone = :zone ORDER BY e.timestamp")
    List<SecurityEvent> findNightEventsForZone(@Param("start") LocalDateTime start,
                                               @Param("end") LocalDateTime end,
                                               @Param("zone") String zone);

    List<SecurityEvent> findByEntityId(String entityId);
}
