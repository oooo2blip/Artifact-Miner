package com.artifactminer.model;

public class DigEvent {
    
    private DigEventType type;
    private String name;
    private String message;
    private Integer mineralChange;
    private Integer fragmentBonus;
    private ArtifactDefinition directArtifact;

    public enum DigEventType {
        CAVE_COLLAPSE,
        ANCIENT_ECHO,
        RARE_RELIC_FIND,
        GEODE_DISCOVERY,
        FOSSIL_CLUSTER,
        TIME_RIFT
    }

    public DigEvent() {
    }

    public DigEventType getType() {
        return type;
    }

    public void setType(DigEventType type) {
        this.type = type;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Integer getMineralChange() {
        return mineralChange;
    }

    public void setMineralChange(Integer mineralChange) {
        this.mineralChange = mineralChange;
    }

    public Integer getFragmentBonus() {
        return fragmentBonus;
    }

    public void setFragmentBonus(Integer fragmentBonus) {
        this.fragmentBonus = fragmentBonus;
    }

    public ArtifactDefinition getDirectArtifact() {
        return directArtifact;
    }

    public void setDirectArtifact(ArtifactDefinition directArtifact) {
        this.directArtifact = directArtifact;
    }
}
