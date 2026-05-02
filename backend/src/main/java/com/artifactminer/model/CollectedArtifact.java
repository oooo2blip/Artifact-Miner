package com.artifactminer.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "collected_artifacts")
public class CollectedArtifact {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "artifact_definition_id", nullable = false)
    private ArtifactDefinition artifactDefinition;
    
    @Column(name = "collected_at", nullable = false)
    private LocalDateTime collectedAt;
    
    @Column(name = "count", nullable = false)
    private Integer count = 1;

    public CollectedArtifact() {
    }

    public CollectedArtifact(ArtifactDefinition artifactDefinition) {
        this.artifactDefinition = artifactDefinition;
        this.collectedAt = LocalDateTime.now();
        this.count = 1;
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

    public LocalDateTime getCollectedAt() {
        return collectedAt;
    }

    public void setCollectedAt(LocalDateTime collectedAt) {
        this.collectedAt = collectedAt;
    }

    public Integer getCount() {
        return count;
    }

    public void setCount(Integer count) {
        this.count = count;
    }

    public void incrementCount() {
        this.count++;
    }
}
