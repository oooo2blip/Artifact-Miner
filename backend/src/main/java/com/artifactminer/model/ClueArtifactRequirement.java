package com.artifactminer.model;

import jakarta.persistence.*;

@Entity
@Table(name = "clue_artifact_requirements")
public class ClueArtifactRequirement {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "clue_id", nullable = false)
    private CivilizationClue clue;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "artifact_id", nullable = false)
    private ArtifactDefinition artifact;
    
    @Column(name = "requirement_order", nullable = false)
    private Integer requirementOrder = 0;

    public ClueArtifactRequirement() {
    }

    public ClueArtifactRequirement(CivilizationClue clue, ArtifactDefinition artifact, int order) {
        this.clue = clue;
        this.artifact = artifact;
        this.requirementOrder = order;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public CivilizationClue getClue() {
        return clue;
    }

    public void setClue(CivilizationClue clue) {
        this.clue = clue;
    }

    public ArtifactDefinition getArtifact() {
        return artifact;
    }

    public void setArtifact(ArtifactDefinition artifact) {
        this.artifact = artifact;
    }

    public Integer getRequirementOrder() {
        return requirementOrder;
    }

    public void setRequirementOrder(Integer requirementOrder) {
        this.requirementOrder = requirementOrder;
    }
}
