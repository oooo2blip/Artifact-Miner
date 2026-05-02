package com.artifactminer.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "explored_tiles", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"game_state_id", "x", "y", "depth_level"})
})
public class ExploredTile {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "game_state_id", nullable = false)
    private Long gameStateId;
    
    @Column(name = "x", nullable = false)
    private Integer x;
    
    @Column(name = "y", nullable = false)
    private Integer y;
    
    @Column(name = "depth_level", nullable = false)
    private Integer depthLevel;
    
    @Column(name = "explored_at", nullable = false)
    private LocalDateTime exploredAt;
    
    @Column(name = "is_mined", nullable = false)
    private Boolean isMined = false;
    
    @Column(name = "mined_at")
    private LocalDateTime minedAt;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "structure_type")
    private StructureType structureType;
    
    @Column(name = "visibility_radius", nullable = false)
    private Integer visibilityRadius = 1;

    public ExploredTile() {
        this.exploredAt = LocalDateTime.now();
    }

    public ExploredTile(Long gameStateId, int x, int y, int depthLevel, 
                        StructureType structureType, int visibilityRadius) {
        this.gameStateId = gameStateId;
        this.x = x;
        this.y = y;
        this.depthLevel = depthLevel;
        this.structureType = structureType;
        this.visibilityRadius = visibilityRadius;
        this.exploredAt = LocalDateTime.now();
        this.isMined = false;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getGameStateId() {
        return gameStateId;
    }

    public void setGameStateId(Long gameStateId) {
        this.gameStateId = gameStateId;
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

    public Integer getDepthLevel() {
        return depthLevel;
    }

    public void setDepthLevel(Integer depthLevel) {
        this.depthLevel = depthLevel;
    }

    public LocalDateTime getExploredAt() {
        return exploredAt;
    }

    public void setExploredAt(LocalDateTime exploredAt) {
        this.exploredAt = exploredAt;
    }

    public Boolean getIsMined() {
        return isMined;
    }

    public void setIsMined(Boolean isMined) {
        this.isMined = isMined;
        if (isMined) {
            this.minedAt = LocalDateTime.now();
        }
    }

    public LocalDateTime getMinedAt() {
        return minedAt;
    }

    public void setMinedAt(LocalDateTime minedAt) {
        this.minedAt = minedAt;
    }

    public StructureType getStructureType() {
        return structureType;
    }

    public void setStructureType(StructureType structureType) {
        this.structureType = structureType;
    }

    public Integer getVisibilityRadius() {
        return visibilityRadius;
    }

    public void setVisibilityRadius(Integer visibilityRadius) {
        this.visibilityRadius = visibilityRadius;
    }
}
