package com.artifactminer.model;

public enum StructureType {
    MAIN_CORRIDOR("主干通道", "主要的交通路径，资源分布均匀", 1.0, 1.0, 1.0),
    BRANCH_PASSAGE("支路区域", "分支探索区域，可能有特殊发现", 0.8, 1.2, 1.1),
    ENCLOSED_CHAMBER("封闭遗迹室", "被遗忘的古代遗迹，遗物丰富", 0.5, 2.0, 1.5),
    MINERAL_VEIN("矿脉区", "富含矿物的区域", 2.0, 0.5, 0.8),
    FRAGMENT_CACHE("碎片储藏区", "遗物碎片集中区域", 0.6, 2.5, 1.0),
    NATURAL_CAVE("天然洞穴", "随机生成的洞穴，危险与机遇并存", 1.0, 1.0, 1.5),
    ANCIENT_RUINS("古代废墟", "文明遗迹，事件概率高", 0.7, 1.5, 2.0),
    ABYSSAL_PIT("深渊坑", "极深区域，稀有遗物产地", 0.8, 3.0, 1.0);

    private final String name;
    private final String description;
    private final double mineralMultiplier;
    private final double fragmentMultiplier;
    private final double eventMultiplier;

    StructureType(String name, String description, double mineralMultiplier, double fragmentMultiplier, double eventMultiplier) {
        this.name = name;
        this.description = description;
        this.mineralMultiplier = mineralMultiplier;
        this.fragmentMultiplier = fragmentMultiplier;
        this.eventMultiplier = eventMultiplier;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public double getMineralMultiplier() {
        return mineralMultiplier;
    }

    public double getFragmentMultiplier() {
        return fragmentMultiplier;
    }

    public double getEventMultiplier() {
        return eventMultiplier;
    }
}
