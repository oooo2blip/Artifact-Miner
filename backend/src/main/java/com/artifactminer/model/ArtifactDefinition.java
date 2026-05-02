package com.artifactminer.model;

import jakarta.persistence.*;

@Entity
@Table(name = "artifact_definitions")
public class ArtifactDefinition {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "name", nullable = false, unique = true)
    private String name;
    
    @Column(name = "description", nullable = false, length = 500)
    private String description;
    
    @Column(name = "fragments_required", nullable = false)
    private Integer fragmentsRequired;
    
    @Column(name = "rarity", nullable = false)
    @Enumerated(EnumType.STRING)
    private Rarity rarity;

    public ArtifactDefinition() {
    }

    public ArtifactDefinition(String name, String description, Integer fragmentsRequired, Rarity rarity) {
        this.name = name;
        this.description = description;
        this.fragmentsRequired = fragmentsRequired;
        this.rarity = rarity;
    }

    public enum Rarity {
        COMMON,
        UNCOMMON,
        RARE,
        EPIC,
        LEGENDARY
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public Integer getFragmentsRequired() {
        return fragmentsRequired;
    }

    public void setFragmentsRequired(Integer fragmentsRequired) {
        this.fragmentsRequired = fragmentsRequired;
    }

    public Rarity getRarity() {
        return rarity;
    }

    public void setRarity(Rarity rarity) {
        this.rarity = rarity;
    }
}
