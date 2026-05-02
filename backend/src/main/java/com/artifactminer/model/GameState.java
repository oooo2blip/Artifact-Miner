package com.artifactminer.model;

import jakarta.persistence.*;

@Entity
@Table(name = "game_state")
public class GameState {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "mineral_count", nullable = false)
    private Integer mineralCount = 0;
    
    @Column(name = "upgrade_level", nullable = false)
    private Integer upgradeLevel = 1;
    
    @Column(name = "total_digs", nullable = false)
    private Integer totalDigs = 0;
    
    @Column(name = "artifacts_collected", nullable = false)
    private Integer artifactsCollected = 0;
    
    @Version
    private Long version;

    public GameState() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getMineralCount() {
        return mineralCount;
    }

    public void setMineralCount(Integer mineralCount) {
        this.mineralCount = mineralCount;
    }

    public void addMinerals(Integer amount) {
        this.mineralCount += amount;
    }

    public void subtractMinerals(Integer amount) {
        this.mineralCount = Math.max(0, this.mineralCount - amount);
    }

    public Integer getUpgradeLevel() {
        return upgradeLevel;
    }

    public void setUpgradeLevel(Integer upgradeLevel) {
        this.upgradeLevel = upgradeLevel;
    }

    public void incrementUpgradeLevel() {
        this.upgradeLevel++;
    }

    public Integer getTotalDigs() {
        return totalDigs;
    }

    public void setTotalDigs(Integer totalDigs) {
        this.totalDigs = totalDigs;
    }

    public void incrementTotalDigs() {
        this.totalDigs++;
    }

    public Integer getArtifactsCollected() {
        return artifactsCollected;
    }

    public void setArtifactsCollected(Integer artifactsCollected) {
        this.artifactsCollected = artifactsCollected;
    }

    public void incrementArtifactsCollected() {
        this.artifactsCollected++;
    }
}
