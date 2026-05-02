package com.artifactminer.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "tools", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"game_state_id", "tool_type"})
})
public class Tool {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "tool_type", nullable = false)
    private ToolType toolType;
    
    @Column(name = "level", nullable = false)
    private Integer level = 1;
    
    @Column(name = "current_durability", nullable = false)
    private Integer currentDurability;
    
    @Column(name = "max_durability", nullable = false)
    private Integer maxDurability;
    
    @Column(name = "is_equipped", nullable = false)
    private Boolean isEquipped = false;
    
    @Column(name = "game_state_id", nullable = false)
    private Long gameStateId;
    
    @Column(name = "total_uses", nullable = false)
    private Integer totalUses = 0;
    
    @Column(name = "last_used_at")
    private LocalDateTime lastUsedAt;
    
    @Column(name = "is_unlocked", nullable = false)
    private Boolean isUnlocked = false;
    
    @Column(name = "unlock_cost_minerals")
    private Integer unlockCostMinerals;

    public Tool() {
    }

    public Tool(ToolType toolType, Long gameStateId) {
        this.toolType = toolType;
        this.gameStateId = gameStateId;
        this.level = 1;
        this.currentDurability = getInitialMaxDurability(toolType, 1);
        this.maxDurability = getInitialMaxDurability(toolType, 1);
        this.isEquipped = false;
        this.totalUses = 0;
        this.isUnlocked = false;
        this.unlockCostMinerals = getInitialUnlockCost(toolType);
    }

    private int getInitialMaxDurability(ToolType type, int level) {
        return 50 + (level - 1) * 20;
    }

    private int getInitialUnlockCost(ToolType type) {
        return switch (type) {
            case METAL_DETECTOR -> 100;
            case RELIC_RESONATOR -> 150;
            case DEEP_PROBE -> 200;
        };
    }

    public int getUpgradeCost() {
        return (int) (50 * Math.pow(1.5, level - 1));
    }

    public boolean use() {
        if (currentDurability <= 0) {
            return false;
        }
        currentDurability--;
        totalUses++;
        lastUsedAt = LocalDateTime.now();
        return true;
    }

    public void repair() {
        this.currentDurability = this.maxDurability;
    }

    public void upgrade() {
        this.level++;
        this.maxDurability = getInitialMaxDurability(this.toolType, this.level);
        this.currentDurability = this.maxDurability;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public ToolType getToolType() {
        return toolType;
    }

    public void setToolType(ToolType toolType) {
        this.toolType = toolType;
    }

    public Integer getLevel() {
        return level;
    }

    public void setLevel(Integer level) {
        this.level = level;
    }

    public Integer getCurrentDurability() {
        return currentDurability;
    }

    public void setCurrentDurability(Integer currentDurability) {
        this.currentDurability = currentDurability;
    }

    public Integer getMaxDurability() {
        return maxDurability;
    }

    public void setMaxDurability(Integer maxDurability) {
        this.maxDurability = maxDurability;
    }

    public Boolean getIsEquipped() {
        return isEquipped;
    }

    public void setIsEquipped(Boolean isEquipped) {
        this.isEquipped = isEquipped;
    }

    public Long getGameStateId() {
        return gameStateId;
    }

    public void setGameStateId(Long gameStateId) {
        this.gameStateId = gameStateId;
    }

    public Integer getTotalUses() {
        return totalUses;
    }

    public void setTotalUses(Integer totalUses) {
        this.totalUses = totalUses;
    }

    public LocalDateTime getLastUsedAt() {
        return lastUsedAt;
    }

    public void setLastUsedAt(LocalDateTime lastUsedAt) {
        this.lastUsedAt = lastUsedAt;
    }

    public Boolean getIsUnlocked() {
        return isUnlocked;
    }

    public void setIsUnlocked(Boolean isUnlocked) {
        this.isUnlocked = isUnlocked;
    }

    public Integer getUnlockCostMinerals() {
        return unlockCostMinerals;
    }

    public void setUnlockCostMinerals(Integer unlockCostMinerals) {
        this.unlockCostMinerals = unlockCostMinerals;
    }

    public double getCurrentMineralMultiplier() {
        return toolType.getMineralMultiplier(level);
    }

    public double getCurrentFragmentMultiplier() {
        return toolType.getFragmentMultiplier(level);
    }

    public double getCurrentDepthMultiplier() {
        return toolType.getDepthMultiplier(level);
    }
}
