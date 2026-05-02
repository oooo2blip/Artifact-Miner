package com.artifactminer.service;

import com.artifactminer.model.GameState;
import com.artifactminer.model.Tool;
import com.artifactminer.model.ToolType;
import com.artifactminer.repository.GameStateRepository;
import com.artifactminer.repository.ToolRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class ToolService {
    
    @Autowired
    private ToolRepository toolRepository;
    
    @Autowired
    private GameStateRepository gameStateRepository;

    @Transactional
    public void initializeTools(Long gameStateId) {
        if (toolRepository.count() > 0) {
            return;
        }
        
        for (ToolType type : ToolType.values()) {
            Tool tool = new Tool(type, gameStateId);
            if (type == ToolType.METAL_DETECTOR) {
                tool.setIsUnlocked(true);
            }
            toolRepository.save(tool);
        }
    }

    public List<Tool> getPlayerTools(Long gameStateId) {
        return toolRepository.findByGameStateId(gameStateId);
    }

    public List<Tool> getUnlockedTools(Long gameStateId) {
        return toolRepository.findByGameStateIdAndIsUnlockedTrue(gameStateId);
    }

    public Optional<Tool> getEquippedTool(Long gameStateId) {
        return toolRepository.findByGameStateIdAndIsEquippedTrue(gameStateId);
    }

    @Transactional
    public Map<String, Object> unlockTool(Long gameStateId, ToolType toolType) {
        Map<String, Object> result = new HashMap<>();
        
        Optional<Tool> toolOpt = toolRepository.findByGameStateIdAndToolType(gameStateId, toolType);
        
        if (toolOpt.isEmpty()) {
            result.put("success", false);
            result.put("message", "工具不存在");
            return result;
        }
        
        Tool tool = toolOpt.get();
        
        if (tool.getIsUnlocked()) {
            result.put("success", false);
            result.put("message", "该工具已解锁");
            return result;
        }
        
        GameState gameState = gameStateRepository.findById(gameStateId).orElseThrow();
        
        if (gameState.getMineralCount() < tool.getUnlockCostMinerals()) {
            result.put("success", false);
            result.put("message", "矿物不足，需要 " + tool.getUnlockCostMinerals() + " 个矿物");
            result.put("required", tool.getUnlockCostMinerals());
            result.put("current", gameState.getMineralCount());
            return result;
        }
        
        gameState.subtractMinerals(tool.getUnlockCostMinerals());
        gameStateRepository.save(gameState);
        
        tool.setIsUnlocked(true);
        toolRepository.save(tool);
        
        result.put("success", true);
        result.put("message", "成功解锁「" + toolType.getName() + "」！");
        result.put("tool", tool);
        result.put("remainingMinerals", gameState.getMineralCount());
        
        return result;
    }

    @Transactional
    public Map<String, Object> equipTool(Long gameStateId, ToolType toolType) {
        Map<String, Object> result = new HashMap<>();
        
        Optional<Tool> toolOpt = toolRepository.findByGameStateIdAndToolType(gameStateId, toolType);
        
        if (toolOpt.isEmpty()) {
            result.put("success", false);
            result.put("message", "工具不存在");
            return result;
        }
        
        Tool tool = toolOpt.get();
        
        if (!tool.getIsUnlocked()) {
            result.put("success", false);
            result.put("message", "该工具尚未解锁");
            return result;
        }
        
        Optional<Tool> currentlyEquipped = toolRepository.findByGameStateIdAndIsEquippedTrue(gameStateId);
        currentlyEquipped.ifPresent(t -> {
            t.setIsEquipped(false);
            toolRepository.save(t);
        });
        
        tool.setIsEquipped(true);
        toolRepository.save(tool);
        
        result.put("success", true);
        result.put("message", "已装备「" + toolType.getName() + "」");
        result.put("tool", tool);
        
        return result;
    }

    @Transactional
    public Map<String, Object> unequipTool(Long gameStateId) {
        Map<String, Object> result = new HashMap<>();
        
        Optional<Tool> currentlyEquipped = toolRepository.findByGameStateIdAndIsEquippedTrue(gameStateId);
        
        if (currentlyEquipped.isEmpty()) {
            result.put("success", false);
            result.put("message", "当前没有装备中的工具");
            return result;
        }
        
        Tool tool = currentlyEquipped.get();
        tool.setIsEquipped(false);
        toolRepository.save(tool);
        
        result.put("success", true);
        result.put("message", "已卸下「" + tool.getToolType().getName() + "」");
        result.put("tool", tool);
        
        return result;
    }

    @Transactional
    public Map<String, Object> upgradeTool(Long gameStateId, ToolType toolType) {
        Map<String, Object> result = new HashMap<>();
        
        Optional<Tool> toolOpt = toolRepository.findByGameStateIdAndToolType(gameStateId, toolType);
        
        if (toolOpt.isEmpty()) {
            result.put("success", false);
            result.put("message", "工具不存在");
            return result;
        }
        
        Tool tool = toolOpt.get();
        
        if (!tool.getIsUnlocked()) {
            result.put("success", false);
            result.put("message", "该工具尚未解锁");
            return result;
        }
        
        if (tool.getLevel() >= toolType.getMaxLevel()) {
            result.put("success", false);
            result.put("message", toolType.getName() + "已达最高等级");
            result.put("currentLevel", tool.getLevel());
            return result;
        }
        
        GameState gameState = gameStateRepository.findById(gameStateId).orElseThrow();
        int cost = tool.getUpgradeCost();
        
        if (gameState.getMineralCount() < cost) {
            result.put("success", false);
            result.put("message", "矿物不足，需要 " + cost + " 个矿物");
            result.put("required", cost);
            result.put("current", gameState.getMineralCount());
            return result;
        }
        
        gameState.subtractMinerals(cost);
        gameStateRepository.save(gameState);
        
        tool.upgrade();
        toolRepository.save(tool);
        
        int newLevel = tool.getLevel();
        result.put("success", true);
        result.put("message", toolType.getName() + "升级成功！当前等级: Lv." + newLevel);
        result.put("tool", tool);
        result.put("newLevel", newLevel);
        result.put("nextCost", tool.getUpgradeCost());
        result.put("remainingMinerals", gameState.getMineralCount());
        
        return result;
    }

    @Transactional
    public Map<String, Object> repairTool(Long gameStateId, ToolType toolType) {
        Map<String, Object> result = new HashMap<>();
        
        Optional<Tool> toolOpt = toolRepository.findByGameStateIdAndToolType(gameStateId, toolType);
        
        if (toolOpt.isEmpty()) {
            result.put("success", false);
            result.put("message", "工具不存在");
            return result;
        }
        
        Tool tool = toolOpt.get();
        
        if (!tool.getIsUnlocked()) {
            result.put("success", false);
            result.put("message", "该工具尚未解锁");
            return result;
        }
        
        if (tool.getCurrentDurability() >= tool.getMaxDurability()) {
            result.put("success", false);
            result.put("message", "工具耐久已满");
            return result;
        }
        
        GameState gameState = gameStateRepository.findById(gameStateId).orElseThrow();
        int durabilityNeeded = tool.getMaxDurability() - tool.getCurrentDurability();
        int cost = durabilityNeeded * 2;
        
        if (gameState.getMineralCount() < cost) {
            result.put("success", false);
            result.put("message", "矿物不足，需要 " + cost + " 个矿物");
            result.put("required", cost);
            result.put("current", gameState.getMineralCount());
            return result;
        }
        
        gameState.subtractMinerals(cost);
        gameStateRepository.save(gameState);
        
        tool.repair();
        toolRepository.save(tool);
        
        result.put("success", true);
        result.put("message", toolType.getName() + "已修复完成！");
        result.put("tool", tool);
        result.put("remainingMinerals", gameState.getMineralCount());
        
        return result;
    }

    public boolean useEquippedTool(Long gameStateId) {
        Optional<Tool> toolOpt = toolRepository.findByGameStateIdAndIsEquippedTrue(gameStateId);
        
        if (toolOpt.isEmpty()) {
            return false;
        }
        
        Tool tool = toolOpt.get();
        
        if (tool.getCurrentDurability() <= 0) {
            return false;
        }
        
        tool.use();
        toolRepository.save(tool);
        
        return true;
    }

    public Map<String, Double> getEquippedToolMultipliers(Long gameStateId) {
        Map<String, Double> multipliers = new HashMap<>();
        multipliers.put("mineral", 1.0);
        multipliers.put("fragment", 1.0);
        multipliers.put("depth", 1.0);
        
        Optional<Tool> toolOpt = toolRepository.findByGameStateIdAndIsEquippedTrue(gameStateId);
        
        if (toolOpt.isPresent()) {
            Tool tool = toolOpt.get();
            if (tool.getCurrentDurability() > 0) {
                multipliers.put("mineral", tool.getCurrentMineralMultiplier());
                multipliers.put("fragment", tool.getCurrentFragmentMultiplier());
                multipliers.put("depth", tool.getCurrentDepthMultiplier());
            }
        }
        
        return multipliers;
    }
}
