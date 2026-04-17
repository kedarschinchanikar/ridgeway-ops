package com.ridgeway.ops.repository;

import com.ridgeway.ops.model.Incident;
import com.ridgeway.ops.model.IncidentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface IncidentRepository extends JpaRepository<Incident, Long> {

    List<Incident> findByStatus(IncidentStatus status);

    List<Incident> findByNeedsFollowUpTrue();

    List<Incident> findByEscalatedTrue();

    List<Incident> findByZone(String zone);
}
