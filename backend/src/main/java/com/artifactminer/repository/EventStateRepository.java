package com.artifactminer.repository;

import com.artifactminer.model.EventState;
import com.artifactminer.model.DigEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EventStateRepository extends JpaRepository<EventState, Long> {
    
    List<EventState> findByIsActiveTrueAndUsesRemainingGreaterThan(Integer usesRemaining);
    
    Optional<EventState> findByEventTypeAndIsActiveTrue(DigEvent.DigEventType eventType);
    
    List<EventState> findByEventType(DigEvent.DigEventType eventType);
    
    List<EventState> findAllByOrderByCreatedAtDesc();
}
