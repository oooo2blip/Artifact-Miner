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
    
    @Column(name = "current_stratum", nullable = false)
    private String currentStratum = "SURFACE";
    
    @Column(name = "efficiency_level", nullable = false)
    private Integer efficiencyLevel = 1;
    
    @Column(name = "rarity_level", nullable = false)
    private Integer rarityLevel = 1;
    
    @Column(name = "stability_level", nullable = false)
    private Integer stabilityLevel = 1;
    
    @Column(name = "world_seed", nullable = false)
    private Long worldSeed = System.currentTimeMillis();
    
    @Column(name = "current_exploration_x", nullable = false)
    private Integer currentExplorationX = 7;
    
    @Column(name = "current_exploration_y", nullable = false)
    private Integer currentExplorationY = 7;
    
    @Column(name = "exploration_depth_level", nullable = false)
    private Integer explorationDepthLevel = 1;
    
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

    public String getCurrentStratum() {
        return currentStratum;
    }

    public void setCurrentStratum(String currentStratum) {
        this.currentStratum = currentStratum;
    }

    public Integer getEfficiencyLevel() {
        return efficiencyLevel;
    }

    public void setEfficiencyLevel(Integer efficiencyLevel) {
        this.efficiencyLevel = efficiencyLevel;
    }

    public void incrementEfficiencyLevel() {
        this.efficiencyLevel++;
    }

    public Integer getRarityLevel() {
        return rarityLevel;
    }

    public void setRarityLevel(Integer rarityLevel) {
        this.rarityLevel = rarityLevel;
    }

    public void incrementRarityLevel() {
        this.rarityLevel++;
    }

    public Integer getStabilityLevel() {
        return stabilityLevel;
    }

    public void setStabilityLevel(Integer stabilityLevel) {
        this.stabilityLevel = stabilityLevel;
    }

    public void incrementStabilityLevel() {
        this.stabilityLevel++;
    }

    public Long getWorldSeed() {
        return worldSeed;
    }

    public void setWorldSeed(Long worldSeed) {
        this.worldSeed = worldSeed;
    }

    public Integer getCurrentExplorationX() {
        return currentExplorationX;
    }

    public void setCurrentExplorationX(Integer currentExplorationX) {
        this.currentExplorationX = currentExplorationX;
    }

    public Integer getCurrentExplorationY() {
        return currentExplorationY;
    }

    public void setCurrentExplorationY(Integer currentExplorationY) {
        this.currentExplorationY = currentExplorationY;
    }

    public Integer getExplorationDepthLevel() {
        return explorationDepthLevel;
    }

    public void setExplorationDepthLevel(Integer explorationDepthLevel) {
        this.explorationDepthLevel = explorationDepthLevel;
    }
}
