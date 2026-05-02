package com.artifactminer.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "clue_progress", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"game_state_id", "clue_id"})
})
public class ClueProgress {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "game_state_id", nullable = false)
    private Long gameStateId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "clue_id", nullable = false)
    private CivilizationClue clue;
    
    @Column(name = "is_unlocked", nullable = false)
    private Boolean isUnlocked = false;
    
    @Column(name = "unlocked_at")
    private LocalDateTime unlockedAt;
    
    @Column(name = "collected_artifacts_count", nullable = false)
    private Integer collectedArtifactsCount = 0;
    
    @Column(name = "total_requirements_count", nullable = false)
    private Integer totalRequirementsCount = 0;

    public ClueProgress() {
    }

    public ClueProgress(Long gameStateId, CivilizationClue clue) {
        this.gameStateId = gameStateId;
        this.clue = clue;
        this.isUnlocked = false;
        this.collectedArtifactsCount = 0;
        this.totalRequirementsCount = clue.getArtifactRequirements().size();
    }

    public void unlock() {
        this.isUnlocked = true;
        this.unlockedAt = LocalDateTime.now();
    }

    public double getProgressPercentage() {
        if (totalRequirementsCount == 0) return 100.0;
        return (double) collectedArtifactsCount / totalRequirementsCount * 100;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getGameStateId() {
        return gameStateId;
    }

    public void setGameStateId(Long gameStateId) {
        this.gameStateId = gameStateId;
    }

    public CivilizationClue getClue() {
        return clue;
    }

    public void setClue(CivilizationClue clue) {
        this.clue = clue;
    }

    public Boolean getIsUnlocked() {
        return isUnlocked;
    }

    public void setIsUnlocked(Boolean isUnlocked) {
        this.isUnlocked = isUnlocked;
        if (isUnlocked && this.unlockedAt == null) {
            this.unlockedAt = LocalDateTime.now();
        }
    }

    public LocalDateTime getUnlockedAt() {
        return unlockedAt;
    }

    public void setUnlockedAt(LocalDateTime unlockedAt) {
        this.unlockedAt = unlockedAt;
    }

    public Integer getCollectedArtifactsCount() {
        return collectedArtifactsCount;
    }

    public void setCollectedArtifactsCount(Integer collectedArtifactsCount) {
        this.collectedArtifactsCount = collectedArtifactsCount;
    }

    public Integer getTotalRequirementsCount() {
        return totalRequirementsCount;
    }

    public void setTotalRequirementsCount(Integer totalRequirementsCount) {
        this.totalRequirementsCount = totalRequirementsCount;
    }
}
