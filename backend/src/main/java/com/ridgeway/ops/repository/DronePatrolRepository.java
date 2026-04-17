package com.ridgeway.ops.repository;

import com.ridgeway.ops.model.DronePatrol;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface DronePatrolRepository extends JpaRepository<DronePatrol, Long> {

    List<DronePatrol> findByStartTimeBetween(LocalDateTime start, LocalDateTime end);

    List<DronePatrol> findByReactiveTrue();
}
