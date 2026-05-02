package com.artifactminer.model;

public class DigResult {
    
    private DigResultType type;
    private Integer minerals;
    private ArtifactDefinition artifactFragment;
    private Integer fragmentsCollected;
    private Integer fragmentsRequired;
    private Boolean artifactSynthesized;
    private ArtifactDefinition synthesizedArtifact;
    private String message;

    public enum DigResultType {
        MINERAL,
        FRAGMENT,
        EMPTY,
        SYNTHESIZED
    }

    public DigResult() {
    }

    public DigResult(DigResultType type, Integer minerals) {
        this.type = type;
        this.minerals = minerals;
    }

    public DigResult(DigResultType type, ArtifactDefinition artifactFragment, 
                     Integer fragmentsCollected, Integer fragmentsRequired) {
        this.type = type;
        this.artifactFragment = artifactFragment;
        this.fragmentsCollected = fragmentsCollected;
        this.fragmentsRequired = fragmentsRequired;
    }

    public DigResult(DigResultType type, String message) {
        this.type = type;
        this.message = message;
    }

    public DigResultType getType() {
        return type;
    }

    public void setType(DigResultType type) {
        this.type = type;
    }

    public Integer getMinerals() {
        return minerals;
    }

    public void setMinerals(Integer minerals) {
        this.minerals = minerals;
    }

    public ArtifactDefinition getArtifactFragment() {
        return artifactFragment;
    }

    public void setArtifactFragment(ArtifactDefinition artifactFragment) {
        this.artifactFragment = artifactFragment;
    }

    public Integer getFragmentsCollected() {
        return fragmentsCollected;
    }

    public void setFragmentsCollected(Integer fragmentsCollected) {
        this.fragmentsCollected = fragmentsCollected;
    }

    public Integer getFragmentsRequired() {
        return fragmentsRequired;
    }

    public void setFragmentsRequired(Integer fragmentsRequired) {
        this.fragmentsRequired = fragmentsRequired;
    }

    public Boolean getArtifactSynthesized() {
        return artifactSynthesized;
    }

    public void setArtifactSynthesized(Boolean artifactSynthesized) {
        this.artifactSynthesized = artifactSynthesized;
    }

    public ArtifactDefinition getSynthesizedArtifact() {
        return synthesizedArtifact;
    }

    public void setSynthesizedArtifact(ArtifactDefinition synthesizedArtifact) {
        this.synthesizedArtifact = synthesizedArtifact;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
