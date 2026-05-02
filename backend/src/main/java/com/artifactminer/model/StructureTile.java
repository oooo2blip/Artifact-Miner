package com.artifactminer.model;

import jakarta.persistence.*;

@Entity
@Table(name = "structure_tiles", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"structure_id", "x", "y"})
})
public class StructureTile {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "structure_id", nullable = false)
    private UndergroundStructure structure;
    
    @Column(name = "x", nullable = false)
    private Integer x;
    
    @Column(name = "y", nullable = false)
    private Integer y;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "structure_type", nullable = false)
    private StructureType structureType;
    
    @Column(name = "is_explored", nullable = false)
    private Boolean isExplored = false;
    
    @Column(name = "is_mined", nullable = false)
    private Boolean isMined = false;
    
    @Column(name = "mineral_count")
    private Integer mineralCount = 0;
    
    @Column(name = "has_fragment")
    private Boolean hasFragment = false;
    
    @Column(name = "has_event")
    private Boolean hasEvent = false;
    
    @Column(name = "special_content")
    private String specialContent;

    public StructureTile() {
    }

    public StructureTile(UndergroundStructure structure, int x, int y, StructureType structureType) {
        this.structure = structure;
        this.x = x;
        this.y = y;
        this.structureType = structureType;
        this.isExplored = false;
        this.isMined = false;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public UndergroundStructure getStructure() {
        return structure;
    }

    public void setStructure(UndergroundStructure structure) {
        this.structure = structure;
    }

    public Integer getX() {
        return x;
    }

    public void setX(Integer x) {
        this.x = x;
    }

    public Integer getY() {
        return y;
    }

    public void setY(Integer y) {
        this.y = y;
    }

    public StructureType getStructureType() {
        return structureType;
    }

    public void setStructureType(StructureType structureType) {
        this.structureType = structureType;
    }

    public Boolean getIsExplored() {
        return isExplored;
    }

    public void setIsExplored(Boolean isExplored) {
        this.isExplored = isExplored;
    }

    public Boolean getIsMined() {
        return isMined;
    }

    public void setIsMined(Boolean isMined) {
        this.isMined = isMined;
    }

    public Integer getMineralCount() {
        return mineralCount;
    }

    public void setMineralCount(Integer mineralCount) {
        this.mineralCount = mineralCount;
    }

    public Boolean getHasFragment() {
        return hasFragment;
    }

    public void setHasFragment(Boolean hasFragment) {
        this.hasFragment = hasFragment;
    }

    public Boolean getHasEvent() {
        return hasEvent;
    }

    public void setHasEvent(Boolean hasEvent) {
        this.hasEvent = hasEvent;
    }

    public String getSpecialContent() {
        return specialContent;
    }

    public void setSpecialContent(String specialContent) {
        this.specialContent = specialContent;
    }
}
