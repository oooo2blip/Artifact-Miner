package com.artifactminer.service;

import com.artifactminer.model.ExploredTile;
import com.artifactminer.model.StructureTile;
import com.artifactminer.model.StructureType;
import com.artifactminer.model.UndergroundStructure;
import com.artifactminer.repository.ExploredTileRepository;
import com.artifactminer.repository.StructureTileRepository;
import com.artifactminer.repository.UndergroundStructureRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class ExplorationService {
    
    @Autowired
    private ExploredTileRepository exploredTileRepository;
    
    @Autowired
    private StructureTileRepository structureTileRepository;
    
    @Autowired
    private UndergroundStructureRepository undergroundStructureRepository;
    
    @Autowired
    private UndergroundStructureGenerator structureGenerator;
    
    private static final int VISIBILITY_RADIUS = 1;

    @Transactional
    public UndergroundStructure getOrCreateStructure(Long gameStateId) {
        Optional<UndergroundStructure> existing = undergroundStructureRepository.findByGameStateId(gameStateId);
        
        if (existing.isPresent()) {
            return existing.get();
        }
        
        UndergroundStructure structure = structureGenerator.generate(gameStateId);
        return undergroundStructureRepository.save(structure);
    }

    @Transactional
    public Map<String, Object> explorePosition(Long gameStateId, int x, int y, int depthLevel) {
        Map<String, Object> result = new HashMap<>();
        
        UndergroundStructure structure = getOrCreateStructure(gameStateId);
        
        if (!structure.isValidPosition(x, y)) {
            result.put("success", false);
            result.put("message", "无效的坐标位置");
            return result;
        }
        
        Set<String> visiblePositions = structureGenerator.getVisiblePositions(x, y, VISIBILITY_RADIUS);
        
        List<ExploredTile> newlyExplored = new ArrayList<>();
        int previousExploredCount = countExploredTiles(gameStateId, depthLevel);
        
        for (String pos : visiblePositions) {
            String[] coords = pos.split(",");
            int px = Integer.parseInt(coords[0]);
            int py = Integer.parseInt(coords[1]);
            
            if (structure.isValidPosition(px, py)) {
                boolean alreadyExplored = exploredTileRepository.existsByGameStateIdAndXAndYAndDepthLevel(
                    gameStateId, px, py, depthLevel);
                
                if (!alreadyExplored) {
                    StructureTile tile = structure.getTileAt(px, py);
                    StructureType type = tile != null ? tile.getStructureType() : StructureType.NATURAL_CAVE;
                    
                    ExploredTile exploredTile = new ExploredTile(gameStateId, px, py, depthLevel, type, VISIBILITY_RADIUS);
                    exploredTileRepository.save(exploredTile);
                    newlyExplored.add(exploredTile);
                }
            }
        }
        
        int currentExploredCount = countExploredTiles(gameStateId, depthLevel);
        int totalTiles = structure.getWidth() * structure.getHeight();
        double explorationProgress = (double) currentExploredCount / totalTiles * 100;
        
        result.put("success", true);
        result.put("positionX", x);
        result.put("positionY", y);
        result.put("visibilityRadius", VISIBILITY_RADIUS);
        result.put("visiblePositions", visiblePositions);
        result.put("newlyExploredCount", newlyExplored.size());
        result.put("totalExploredCount", currentExploredCount);
        result.put("totalTiles", totalTiles);
        result.put("explorationProgress", Math.round(explorationProgress * 100.0) / 100.0);
        
        if (!newlyExplored.isEmpty()) {
            result.put("newStructureTypes", extractUniqueStructureTypes(newlyExplored));
        }
        
        return result;
    }

    @Transactional
    public Map<String, Object> minePosition(Long gameStateId, int x, int y, int depthLevel) {
        Map<String, Object> result = new HashMap<>();
        
        Optional<ExploredTile> tileOpt = exploredTileRepository.findByGameStateIdAndXAndYAndDepthLevel(
            gameStateId, x, y, depthLevel);
        
        if (tileOpt.isEmpty()) {
            result.put("success", false);
            result.put("message", "该区域尚未探索，无法挖掘");
            return result;
        }
        
        ExploredTile tile = tileOpt.get();
        
        if (tile.getIsMined()) {
            result.put("success", false);
            result.put("message", "该区域已经挖掘过了");
            return result;
        }
        
        tile.setIsMined(true);
        exploredTileRepository.save(tile);
        
        UndergroundStructure structure = getOrCreateStructure(gameStateId);
        StructureTile structureTile = structure.getTileAt(x, y);
        
        if (structureTile != null) {
            structureTile.setIsMined(true);
            structureTileRepository.save(structureTile);
        }
        
        result.put("success", true);
        result.put("message", "成功挖掘该区域");
        result.put("tile", tile);
        result.put("structureType", structureTile != null ? structureTile.getStructureType() : null);
        
        if (structureTile != null) {
            result.put("mineralCount", structureTile.getMineralCount());
            result.put("hasFragment", structureTile.getHasFragment());
            result.put("hasEvent", structureTile.getHasEvent());
        }
        
        return result;
    }

    public List<ExploredTile> getExploredTiles(Long gameStateId, int depthLevel) {
        return exploredTileRepository.findByGameStateIdAndDepthLevel(gameStateId, depthLevel);
    }

    public int countExploredTiles(Long gameStateId, int depthLevel) {
        return (int) exploredTileRepository.countByGameStateIdAndDepthLevel(gameStateId, depthLevel);
    }

    public int countMinedTiles(Long gameStateId, int depthLevel) {
        return (int) exploredTileRepository.countMinedByGameStateIdAndDepthLevel(gameStateId, depthLevel);
    }

    public Map<String, Object> getExplorationStatus(Long gameStateId, int depthLevel) {
        Map<String, Object> status = new HashMap<>();
        
        UndergroundStructure structure = getOrCreateStructure(gameStateId);
        int totalTiles = structure.getWidth() * structure.getHeight();
        int explored = countExploredTiles(gameStateId, depthLevel);
        int mined = countMinedTiles(gameStateId, depthLevel);
        
        status.put("totalTiles", totalTiles);
        status.put("exploredTiles", explored);
        status.put("minedTiles", mined);
        status.put("unexploredTiles", totalTiles - explored);
        status.put("unminedTiles", explored - mined);
        status.put("explorationProgress", totalTiles > 0 ? (double) explored / totalTiles * 100 : 0);
        status.put("miningProgress", explored > 0 ? (double) mined / explored * 100 : 0);
        status.put("structureSeed", structure.getSeed());
        status.put("structureWidth", structure.getWidth());
        status.put("structureHeight", structure.getHeight());
        
        return status;
    }

    private Set<StructureType> extractUniqueStructureTypes(List<ExploredTile> tiles) {
        Set<StructureType> types = new HashSet<>();
        for (ExploredTile tile : tiles) {
            if (tile.getStructureType() != null) {
                types.add(tile.getStructureType());
            }
        }
        return types;
    }

    @Transactional
    public void resetExploration(Long gameStateId) {
        List<ExploredTile> tiles = exploredTileRepository.findByGameStateId(gameStateId);
        exploredTileRepository.deleteAll(tiles);
    }
}
