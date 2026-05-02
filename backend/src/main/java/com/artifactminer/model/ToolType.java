package com.artifactminer.model;

public enum ToolType {
    METAL_DETECTOR("金属探测器", 
        "提高矿物发现率，可检测地下矿脉分布", 
        "⚙️", 
        new double[]{1.5, 1.8, 2.2, 2.6, 3.0}, 
        new double[]{0, 0, 0, 0, 0}, 
        new double[]{0, 0, 0, 0, 0}),
    
    RELIC_RESONATOR("遗物共振器", 
        "提高遗物碎片发现率，可感应附近的遗物波动", 
        "🔮", 
        new double[]{0, 0, 0, 0, 0}, 
        new double[]{1.5, 1.8, 2.2, 2.6, 3.0}, 
        new double[]{0, 0, 0, 0, 0}),
    
    DEEP_PROBE("深层探针", 
        "提升深层探索效率，减少空挖概率", 
        "🌀", 
        new double[]{1.2, 1.3, 1.4, 1.5, 1.6}, 
        new double[]{1.2, 1.3, 1.4, 1.5, 1.6}, 
        new double[]{1.2, 1.3, 1.4, 1.5, 1.6});

    private final String name;
    private final String description;
    private final String icon;
    private final double[] mineralMultipliers;
    private final double[] fragmentMultipliers;
    private final double[] depthMultipliers;
    private static final int MAX_LEVEL = 5;

    ToolType(String name, String description, String icon, 
             double[] mineralMultipliers, double[] fragmentMultipliers, double[] depthMultipliers) {
        this.name = name;
        this.description = description;
        this.icon = icon;
        this.mineralMultipliers = mineralMultipliers;
        this.fragmentMultipliers = fragmentMultipliers;
        this.depthMultipliers = depthMultipliers;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getIcon() {
        return icon;
    }

    public double getMineralMultiplier(int level) {
        int index = Math.min(level - 1, MAX_LEVEL - 1);
        return mineralMultipliers[index];
    }

    public double getFragmentMultiplier(int level) {
        int index = Math.min(level - 1, MAX_LEVEL - 1);
        return fragmentMultipliers[index];
    }

    public double getDepthMultiplier(int level) {
        int index = Math.min(level - 1, MAX_LEVEL - 1);
        return depthMultipliers[index];
    }

    public int getMaxLevel() {
        return MAX_LEVEL;
    }
}
