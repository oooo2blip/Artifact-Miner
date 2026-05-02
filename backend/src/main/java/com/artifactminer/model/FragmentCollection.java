package com.artifactminer.model;

import jakarta.persistence.*;

@Entity
@Table(name = "fragment_collections")
public class FragmentCollection {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "artifact_definition_id", nullable = false)
    private ArtifactDefinition artifactDefinition;
    
    @Column(name = "fragments_collected", nullable = false)
    private Integer fragmentsCollected = 0;
    
    @Column(name = "is_completed", nullable = false)
    private Boolean isCompleted = false;

    public FragmentCollection() {
    }

    public FragmentCollection(ArtifactDefinition artifactDefinition) {
        this.artifactDefinition = artifactDefinition;
        this.fragmentsCollected = 0;
        this.isCompleted = false;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public ArtifactDefinition getArtifactDefinition() {
        return artifactDefinition;
    }

    public void setArtifactDefinition(ArtifactDefinition artifactDefinition) {
        this.artifactDefinition = artifactDefinition;
    }

    public Integer getFragmentsCollected() {
        return fragmentsCollected;
    }

    public void setFragmentsCollected(Integer fragmentsCollected) {
        this.fragmentsCollected = fragmentsCollected;
    }

    public void addFragment() {
        this.fragmentsCollected++;
        if (this.fragmentsCollected >= this.artifactDefinition.getFragmentsRequired()) {
            this.isCompleted = true;
        }
    }

    public Boolean getIsCompleted() {
        return isCompleted;
    }

    public void setIsCompleted(Boolean isCompleted) {
        this.isCompleted = isCompleted;
    }

    public boolean canSynthesize() {
        return this.fragmentsCollected >= this.artifactDefinition.getFragmentsRequired();
    }
}
