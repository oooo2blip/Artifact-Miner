package com.artifactminer.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "civilization_clues")
public class CivilizationClue {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "clue_code", nullable = false, unique = true)
    private String clueCode;
    
    @Column(name = "clue_name", nullable = false)
    private String clueName;
    
    @Column(name = "description", length = 1000)
    private String description;
    
    @Column(name = "story_fragment", length = 2000)
    private String storyFragment;
    
    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder = 0;
    
    @Column(name = "is_unlocked", nullable = false)
    private Boolean isUnlocked = false;
    
    @Column(name = "unlock_condition")
    private String unlockCondition;
    
    @Column(name = "civilization_era")
    private String civilizationEra;
    
    @Column(name = "theme")
    private String theme;
    
    @OneToMany(mappedBy = "clue", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ClueArtifactRequirement> artifactRequirements = new ArrayList<>();

    public CivilizationClue() {
    }

    public CivilizationClue(String clueCode, String clueName, String description, 
                            String storyFragment, int sortOrder) {
        this.clueCode = clueCode;
        this.clueName = clueName;
        this.description = description;
        this.storyFragment = storyFragment;
        this.sortOrder = sortOrder;
        this.isUnlocked = false;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getClueCode() {
        return clueCode;
    }

    public void setClueCode(String clueCode) {
        this.clueCode = clueCode;
    }

    public String getClueName() {
        return clueName;
    }

    public void setClueName(String clueName) {
        this.clueName = clueName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getStoryFragment() {
        return storyFragment;
    }

    public void setStoryFragment(String storyFragment) {
        this.storyFragment = storyFragment;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public Boolean getIsUnlocked() {
        return isUnlocked;
    }

    public void setIsUnlocked(Boolean isUnlocked) {
        this.isUnlocked = isUnlocked;
    }

    public String getUnlockCondition() {
        return unlockCondition;
    }

    public void setUnlockCondition(String unlockCondition) {
        this.unlockCondition = unlockCondition;
    }

    public String getCivilizationEra() {
        return civilizationEra;
    }

    public void setCivilizationEra(String civilizationEra) {
        this.civilizationEra = civilizationEra;
    }

    public String getTheme() {
        return theme;
    }

    public void setTheme(String theme) {
        this.theme = theme;
    }

    public List<ClueArtifactRequirement> getArtifactRequirements() {
        return artifactRequirements;
    }

    public void setArtifactRequirements(List<ClueArtifactRequirement> artifactRequirements) {
        this.artifactRequirements = artifactRequirements;
    }

    public void addArtifactRequirement(ClueArtifactRequirement requirement) {
        artifactRequirements.add(requirement);
        requirement.setClue(this);
    }
}
