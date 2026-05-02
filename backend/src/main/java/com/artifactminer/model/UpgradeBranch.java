package com.artifactminer.model;

public class UpgradeBranch {
    
    private UpgradeType type;
    private String name;
    private String description;
    private Integer currentLevel;
    private Integer maxLevel;
    private Integer upgradeCost;
    private String icon;

    public enum UpgradeType {
        EFFICIENCY,
        RARITY,
        STABILITY
    }

    public UpgradeBranch() {
    }

    public UpgradeType getType() {
        return type;
    }

    public void setType(UpgradeType type) {
        this.type = type;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getCurrentLevel() {
        return currentLevel;
    }

    public void setCurrentLevel(Integer currentLevel) {
        this.currentLevel = currentLevel;
    }

    public Integer getMaxLevel() {
        return maxLevel;
    }

    public void setMaxLevel(Integer maxLevel) {
        this.maxLevel = maxLevel;
    }

    public Integer getUpgradeCost() {
        return upgradeCost;
    }

    public void setUpgradeCost(Integer upgradeCost) {
        this.upgradeCost = upgradeCost;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }
}
