package com.artifactminer.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "artifact_combinations")
public class ArtifactCombination {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rule_id", nullable = false)
    private CombinationRule combinationRule;
    
    @Column(name = "combined_at", nullable = false)
    private LocalDateTime combinedAt;
    
    @Column(name = "game_state_id", nullable = false)
    private Long gameStateId;
    
    @Column(name = "discovered_combinations")
    private String discoveredCombinations;

    public ArtifactCombination() {
        this.combinedAt = LocalDateTime.now();
    }

    public ArtifactCombination(CombinationRule rule, Long gameStateId) {
        this.combinationRule = rule;
        this.gameStateId = gameStateId;
        this.combinedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public CombinationRule getCombinationRule() {
        return combinationRule;
    }

    public void setCombinationRule(CombinationRule combinationRule) {
        this.combinationRule = combinationRule;
    }

    public LocalDateTime getCombinedAt() {
        return combinedAt;
    }

    public void setCombinedAt(LocalDateTime combinedAt) {
        this.combinedAt = combinedAt;
    }

    public Long getGameStateId() {
        return gameStateId;
    }

    public void setGameStateId(Long gameStateId) {
        this.gameStateId = gameStateId;
    }

    public String getDiscoveredCombinations() {
        return discoveredCombinations;
    }

    public void setDiscoveredCombinations(String discoveredCombinations) {
        this.discoveredCombinations = discoveredCombinations;
    }
}
