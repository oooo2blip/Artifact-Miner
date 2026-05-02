package com.artifactminer.model;

public enum DigDepth {
    SHALLOW("shallow", "浅层挖掘", 1.0, 0.0, 1.0),
    MEDIUM("medium", "中层挖掘", 1.3, 0.05, 1.2),
    DEEP("deep", "深层挖掘", 1.6, 0.15, 1.5);

    private final String code;
    private final String name;
    private final Double rewardMultiplier;
    private final Double riskProbability;
    private final Double rarityMultiplier;

    DigDepth(String code, String name, Double rewardMultiplier, 
             Double riskProbability, Double rarityMultiplier) {
        this.code = code;
        this.name = name;
        this.rewardMultiplier = rewardMultiplier;
        this.riskProbability = riskProbability;
        this.rarityMultiplier = rarityMultiplier;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public Double getRewardMultiplier() {
        return rewardMultiplier;
    }

    public Double getRiskProbability() {
        return riskProbability;
    }

    public Double getRarityMultiplier() {
        return rarityMultiplier;
    }

    public static DigDepth fromCode(String code) {
        for (DigDepth depth : values()) {
            if (depth.code.equals(code)) {
                return depth;
            }
        }
        return SHALLOW;
    }
}
