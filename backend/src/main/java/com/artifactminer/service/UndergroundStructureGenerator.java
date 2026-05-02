package com.artifactminer.service;

import com.artifactminer.model.StructureTile;
import com.artifactminer.model.StructureType;
import com.artifactminer.model.UndergroundStructure;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class UndergroundStructureGenerator {
    
    private static final int DEFAULT_WIDTH = 15;
    private static final int DEFAULT_HEIGHT = 15;
    private static final int VISIBILITY_RADIUS = 2;

    public UndergroundStructure generate(Long gameStateId) {
        return generate(gameStateId, DEFAULT_WIDTH, DEFAULT_HEIGHT, 1);
    }

    public UndergroundStructure generate(Long gameStateId, int width, int height, int depthLevel) {
        Long seed = generateSeed();
        return generateWithSeed(gameStateId, seed, width, height, depthLevel);
    }

    public UndergroundStructure generateWithSeed(Long gameStateId, Long seed, int width, int height, int depthLevel) {
        UndergroundStructure structure = new UndergroundStructure(seed, width, height, depthLevel, gameStateId);
        Random random = new Random(seed);
        
        StructureTile[][] grid = new StructureTile[height][width];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                grid[y][x] = new StructureTile(structure, x, y, StructureType.NATURAL_CAVE);
            }
        }
        
        generateMainCorridors(grid, random, width, height);
        
        generateBranchPassages(grid, random, width, height, depthLevel);
        
        generateSpecialRooms(grid, random, width, height, depthLevel);
        
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                StructureTile tile = grid[y][x];
                populateTileResources(tile, random, depthLevel);
                structure.addTile(tile);
            }
        }
        
        return structure;
    }

    private void generateMainCorridors(StructureTile[][] grid, Random random, int width, int height) {
        int numCorridors = 2 + random.nextInt(2);
        
        for (int i = 0; i < numCorridors; i++) {
            int startY = random.nextInt(height);
            int startX = 0;
            int direction = random.nextBoolean() ? 1 : -1;
            
            int currentX = startX;
            int currentY = startY;
            
            while (currentX >= 0 && currentX < width && currentY >= 0 && currentY < height) {
                StructureTile tile = grid[currentY][currentX];
                tile.setStructureType(StructureType.MAIN_CORRIDOR);
                
                int corridorWidth = 1 + random.nextInt(2);
                for (int dy = -corridorWidth; dy <= corridorWidth; dy++) {
                    int ny = currentY + dy;
                    if (ny >= 0 && ny < height) {
                        grid[ny][currentX].setStructureType(StructureType.MAIN_CORRIDOR);
                    }
                }
                
                currentX++;
                if (random.nextDouble() < 0.3) {
                    currentY += direction * (random.nextBoolean() ? 1 : 0);
                    if (random.nextDouble() < 0.2) {
                        direction = -direction;
                    }
                }
            }
        }
    }

    private void generateBranchPassages(StructureTile[][] grid, Random random, int width, int height, int depthLevel) {
        int numBranches = 5 + random.nextInt(5) + depthLevel * 2;
        
        for (int i = 0; i < numBranches; i++) {
            int startX = random.nextInt(width);
            int startY = random.nextInt(height);
            
            if (grid[startY][startX].getStructureType() == StructureType.MAIN_CORRIDOR) {
                int branchLength = 3 + random.nextInt(6);
                int currentX = startX;
                int currentY = startY;
                
                int dirX = random.nextBoolean() ? 1 : -1;
                int dirY = random.nextBoolean() ? 1 : -1;
                
                for (int j = 0; j < branchLength; j++) {
                    if (currentX >= 0 && currentX < width && currentY >= 0 && currentY < height) {
                        StructureTile tile = grid[currentY][currentX];
                        if (tile.getStructureType() == StructureType.NATURAL_CAVE) {
                            tile.setStructureType(StructureType.BRANCH_PASSAGE);
                        }
                    }
                    
                    if (random.nextDouble() < 0.5) {
                        currentX += dirX;
                    } else {
                        currentY += dirY;
                    }
                    
                    if (random.nextDouble() < 0.25) {
                        dirX = random.nextBoolean() ? 1 : -1;
                        dirY = random.nextBoolean() ? 1 : -1;
                    }
                }
            }
        }
    }

    private void generateSpecialRooms(StructureTile[][] grid, Random random, int width, int height, int depthLevel) {
        int numRooms = 3 + random.nextInt(3) + depthLevel;
        
        for (int i = 0; i < numRooms; i++) {
            int roomX = random.nextInt(width - 3) + 1;
            int roomY = random.nextInt(height - 3) + 1;
            int roomSize = 2 + random.nextInt(2);
            
            StructureType roomType = selectRoomType(random, depthLevel);
            
            for (int dy = -roomSize; dy <= roomSize; dy++) {
                for (int dx = -roomSize; dx <= roomSize; dx++) {
                    int nx = roomX + dx;
                    int ny = roomY + dy;
                    
                    if (nx >= 0 && nx < width && ny >= 0 && ny < height) {
                        StructureTile tile = grid[ny][nx];
                        if (tile.getStructureType() == StructureType.NATURAL_CAVE ||
                            tile.getStructureType() == StructureType.BRANCH_PASSAGE) {
                            tile.setStructureType(roomType);
                        }
                    }
                }
            }
        }
    }

    private StructureType selectRoomType(Random random, int depthLevel) {
        double roll = random.nextDouble();
        double baseProb = 0.1 + depthLevel * 0.05;
        
        if (roll < baseProb * 2) {
            return StructureType.ENCLOSED_CHAMBER;
        } else if (roll < baseProb * 3.5) {
            return StructureType.MINERAL_VEIN;
        } else if (roll < baseProb * 4.5) {
            return StructureType.FRAGMENT_CACHE;
        } else if (roll < baseProb * 5.5) {
            return StructureType.ANCIENT_RUINS;
        } else if (depthLevel >= 3 && roll < baseProb * 6) {
            return StructureType.ABYSSAL_PIT;
        } else {
            return StructureType.ENCLOSED_CHAMBER;
        }
    }

    private void populateTileResources(StructureTile tile, Random random, int depthLevel) {
        StructureType type = tile.getStructureType();
        double mineralMult = type.getMineralMultiplier();
        double fragmentMult = type.getFragmentMultiplier();
        double eventMult = type.getEventMultiplier();
        
        int baseMinerals = (int) (1 + random.nextInt(3 + depthLevel) * mineralMult);
        tile.setMineralCount(baseMinerals);
        
        double fragmentChance = 0.15 * fragmentMult * (1 + depthLevel * 0.1);
        tile.setHasFragment(random.nextDouble() < fragmentChance);
        
        double eventChance = 0.05 * eventMult * (1 + depthLevel * 0.15);
        tile.setHasEvent(random.nextDouble() < eventChance);
    }

    private Long generateSeed() {
        return new Random().nextLong();
    }

    public Set<String> getVisiblePositions(int centerX, int centerY, int radius) {
        Set<String> visible = new HashSet<>();
        
        for (int dy = -radius; dy <= radius; dy++) {
            for (int dx = -radius; dx <= radius; dx++) {
                if (Math.abs(dx) + Math.abs(dy) <= radius) {
                    visible.add((centerX + dx) + "," + (centerY + dy));
                }
            }
        }
        
        return visible;
    }
}
