package com.artifactminer.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "event_states")
public class EventState {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "event_type", nullable = false)
    @Enumerated(EnumType.STRING)
    private DigEvent.DigEventType eventType;
    
    @Column(name = "fragment_bonus")
    private Integer fragmentBonus;
    
    @Column(name = "is_active", nullable = false)
    private Boolean isActive;
    
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "expires_at")
    private LocalDateTime expiresAt;
    
    @Column(name = "uses_remaining")
    private Integer usesRemaining;
    
    @Column(name = "max_uses")
    private Integer maxUses;

    public EventState() {
        this.createdAt = LocalDateTime.now();
        this.isActive = true;
    }

    public EventState(DigEvent.DigEventType eventType) {
        this.eventType = eventType;
        this.createdAt = LocalDateTime.now();
        this.isActive = true;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public DigEvent.DigEventType getEventType() {
        return eventType;
    }

    public void setEventType(DigEvent.DigEventType eventType) {
        this.eventType = eventType;
    }

    public Integer getFragmentBonus() {
        return fragmentBonus;
    }

    public void setFragmentBonus(Integer fragmentBonus) {
        this.fragmentBonus = fragmentBonus;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean active) {
        isActive = active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }

    public Integer getUsesRemaining() {
        return usesRemaining;
    }

    public void setUsesRemaining(Integer usesRemaining) {
        this.usesRemaining = usesRemaining;
    }

    public Integer getMaxUses() {
        return maxUses;
    }

    public void setMaxUses(Integer maxUses) {
        this.maxUses = maxUses;
    }

    public static EventState createFossilClusterEvent(Integer bonusAmount) {
        EventState state = new EventState(DigEvent.DigEventType.FOSSIL_CLUSTER);
        state.setFragmentBonus(bonusAmount);
        state.setUsesRemaining(1);
        state.setMaxUses(1);
        state.setExpiresAt(LocalDateTime.now().plusHours(24));
        return state;
    }
}
