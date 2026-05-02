package com.artifactminer.model;

import jakarta.persistence.*;

@Entity
@Table(name = "strata")
public class Stratum {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "name", nullable = false, unique = true)
    private String name;
    
    @Column(name = "code", nullable = false, unique = true)
    private String code;
    
    @Column(name = "depth_level", nullable = false)
    private Integer depthLevel;
    
    @Column(name = "unlock_cost", nullable = false)
    private Integer unlockCost;
    
    @Column(name = "description", length = 500)
    private String description;
    
    @Column(name = "mineral_min", nullable = false)
    private Integer mineralMin;
    
    @Column(name = "mineral_max", nullable = false)
    private Integer mineralMax;
    
    @Column(name = "mineral_prob", nullable = false)
    private Double mineralProb;
    
    @Column(name = "fragment_prob", nullable = false)
    private Double fragmentProb;
    
    @Column(name = "empty_prob", nullable = false)
    private Double emptyProb;
    
    @Column(name = "rarity_bonus", nullable = false)
    private Double rarityBonus;
    
    @Column(name = "is_locked", nullable = false)
    private Boolean isLocked;

    public Stratum() {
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

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public Integer getDepthLevel() {
        return depthLevel;
    }

    public void setDepthLevel(Integer depthLevel) {
        this.depthLevel = depthLevel;
    }

    public Integer getUnlockCost() {
        return unlockCost;
    }

    public void setUnlockCost(Integer unlockCost) {
        this.unlockCost = unlockCost;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getMineralMin() {
        return mineralMin;
    }

    public void setMineralMin(Integer mineralMin) {
        this.mineralMin = mineralMin;
    }

    public Integer getMineralMax() {
        return mineralMax;
    }

    public void setMineralMax(Integer mineralMax) {
        this.mineralMax = mineralMax;
    }

    public Double getMineralProb() {
        return mineralProb;
    }

    public void setMineralProb(Double mineralProb) {
        this.mineralProb = mineralProb;
    }

    public Double getFragmentProb() {
        return fragmentProb;
    }

    public void setFragmentProb(Double fragmentProb) {
        this.fragmentProb = fragmentProb;
    }

    public Double getEmptyProb() {
        return emptyProb;
    }

    public void setEmptyProb(Double emptyProb) {
        this.emptyProb = emptyProb;
    }

    public Double getRarityBonus() {
        return rarityBonus;
    }

    public void setRarityBonus(Double rarityBonus) {
        this.rarityBonus = rarityBonus;
    }

    public Boolean getIsLocked() {
        return isLocked;
    }

    public void setIsLocked(Boolean locked) {
        isLocked = locked;
    }
}
