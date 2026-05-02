package com.artifactminer.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "underground_structures")
public class UndergroundStructure {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "seed", nullable = false)
    private Long seed;
    
    @Column(name = "width", nullable = false)
    private Integer width;
    
    @Column(name = "height", nullable = false)
    private Integer height;
    
    @Column(name = "depth_level", nullable = false)
    private Integer depthLevel;
    
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "game_state_id")
    private Long gameStateId;
    
    @OneToMany(mappedBy = "structure", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<StructureTile> tiles = new ArrayList<>();

    public UndergroundStructure() {
        this.createdAt = LocalDateTime.now();
    }

    public UndergroundStructure(Long seed, Integer width, Integer height, Integer depthLevel, Long gameStateId) {
        this.seed = seed;
        this.width = width;
        this.height = height;
        this.depthLevel = depthLevel;
        this.gameStateId = gameStateId;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getSeed() {
        return seed;
    }

    public void setSeed(Long seed) {
        this.seed = seed;
    }

    public Integer getWidth() {
        return width;
    }

    public void setWidth(Integer width) {
        this.width = width;
    }

    public Integer getHeight() {
        return height;
    }

    public void setHeight(Integer height) {
        this.height = height;
    }

    public Integer getDepthLevel() {
        return depthLevel;
    }

    public void setDepthLevel(Integer depthLevel) {
        this.depthLevel = depthLevel;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public Long getGameStateId() {
        return gameStateId;
    }

    public void setGameStateId(Long gameStateId) {
        this.gameStateId = gameStateId;
    }

    public List<StructureTile> getTiles() {
        return tiles;
    }

    public void setTiles(List<StructureTile> tiles) {
        this.tiles = tiles;
    }

    public void addTile(StructureTile tile) {
        tiles.add(tile);
        tile.setStructure(this);
    }

    public StructureTile getTileAt(int x, int y) {
        for (StructureTile tile : tiles) {
            if (tile.getX() == x && tile.getY() == y) {
                return tile;
            }
        }
        return null;
    }

    public boolean isValidPosition(int x, int y) {
        return x >= 0 && x < width && y >= 0 && y < height;
    }
}
