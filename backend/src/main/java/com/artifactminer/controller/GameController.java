package com.artifactminer.controller;

import com.artifactminer.model.*;
import com.artifactminer.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = {"http://localhost:5173", "http://127.0.0.1:5173"})
public class GameController {

    @Autowired
    private GameService gameService;

    @Autowired
    private ToolService toolService;

    @Autowired
    private ExplorationService explorationService;

    @Autowired
    private CivilizationClueService civilizationClueService;

    @Autowired
    private ArtifactCombinationService artifactCombinationService;

    @GetMapping("/state")
    public ResponseEntity<Map<String, Object>> getGameState() {
        GameState gameState = gameService.getOrCreateGameState();
        
        List<CollectedArtifact> collectedArtifacts = gameService.getCollectedArtifacts();
        List<FragmentCollection> ongoingCollections = gameService.getOngoingCollections();
        List<Stratum> strata = gameService.getAllStrata();
        List<UpgradeBranch> upgradeBranches = gameService.getUpgradeBranches(gameState);
        
        List<Tool> tools = toolService.getPlayerTools(gameState.getId());
        Optional<Tool> equippedTool = toolService.getEquippedTool(gameState.getId());
        
        Map<String, Object> explorationStatus = explorationService.getExplorationStatus(
            gameState.getId(), gameState.getExplorationDepthLevel());
        
        Map<String, Object> clueProgress = civilizationClueService.getProgressSummary(gameState.getId());
        
        Map<String, Object> result = new HashMap<>();
        result.put("mineralCount", gameState.getMineralCount());
        result.put("upgradeLevel", gameState.getUpgradeLevel());
        result.put("totalDigs", gameState.getTotalDigs());
        result.put("artifactsCollected", gameState.getArtifactsCollected());
        result.put("currentStratum", gameState.getCurrentStratum());
        result.put("efficiencyLevel", gameState.getEfficiencyLevel());
        result.put("rarityLevel", gameState.getRarityLevel());
        result.put("stabilityLevel", gameState.getStabilityLevel());
        result.put("upgradeCost", gameService.getBranchUpgradeCost(gameState.getEfficiencyLevel()));
        result.put("collectedArtifacts", collectedArtifacts);
        result.put("ongoingCollections", ongoingCollections);
        result.put("strata", strata);
        result.put("upgradeBranches", upgradeBranches);
        
        result.put("worldSeed", gameState.getWorldSeed());
        result.put("currentExplorationX", gameState.getCurrentExplorationX());
        result.put("currentExplorationY", gameState.getCurrentExplorationY());
        result.put("explorationDepthLevel", gameState.getExplorationDepthLevel());
        
        result.put("tools", tools);
        result.put("equippedTool", equippedTool.orElse(null));
        
        result.put("explorationStatus", explorationStatus);
        result.put("clueProgress", clueProgress);
        
        return ResponseEntity.ok(result);
    }

    @PostMapping("/dig")
    public ResponseEntity<DigResult> dig(@RequestParam(required = false, defaultValue = "shallow") String depth) {
        DigResult result = gameService.dig(depth);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/upgrade")
    public ResponseEntity<Map<String, Object>> upgrade(@RequestParam String type) {
        Map<String, Object> result = gameService.upgrade(type);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/upgrades")
    public ResponseEntity<List<UpgradeBranch>> getUpgradeBranches() {
        GameState gameState = gameService.getOrCreateGameState();
        List<UpgradeBranch> branches = gameService.getUpgradeBranches(gameState);
        return ResponseEntity.ok(branches);
    }

    @GetMapping("/strata")
    public ResponseEntity<List<Stratum>> getAllStrata() {
        List<Stratum> strata = gameService.getAllStrata();
        return ResponseEntity.ok(strata);
    }

    @PostMapping("/strata/unlock")
    public ResponseEntity<Map<String, Object>> unlockStratum(@RequestParam String code) {
        Map<String, Object> result = gameService.unlockStratum(code);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/strata/select")
    public ResponseEntity<Map<String, Object>> selectStratum(@RequestParam String code) {
        Map<String, Object> result = gameService.selectStratum(code);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/artifacts")
    public ResponseEntity<List<ArtifactDefinition>> getAllArtifacts() {
        List<ArtifactDefinition> artifacts = gameService.getAllArtifactDefinitions();
        return ResponseEntity.ok(artifacts);
    }

    @GetMapping("/artifacts/codex")
    public ResponseEntity<Map<String, Object>> getArtifactCodex() {
        List<ArtifactDefinition> allArtifacts = gameService.getAllArtifactDefinitions();
        List<CollectedArtifact> collected = gameService.getCollectedArtifacts();
        
        Map<String, Boolean> collectedMap = new HashMap<>();
        for (CollectedArtifact ca : collected) {
            collectedMap.put(ca.getArtifactDefinition().getId().toString(), true);
        }
        
        List<CombinationRule> rules = artifactCombinationService.getAvailableRules(false);
        
        Map<String, Object> result = new HashMap<>();
        result.put("allArtifacts", allArtifacts);
        result.put("collectedIds", collectedMap.keySet());
        result.put("totalCount", allArtifacts.size());
        result.put("collectedCount", collected.size());
        result.put("completionRate", allArtifacts.isEmpty() ? 0 : (double) collected.size() / allArtifacts.size());
        result.put("combinationRules", rules);
        
        return ResponseEntity.ok(result);
    }

    @GetMapping("/collected")
    public ResponseEntity<List<CollectedArtifact>> getCollectedArtifacts() {
        List<CollectedArtifact> artifacts = gameService.getCollectedArtifacts();
        return ResponseEntity.ok(artifacts);
    }

    @GetMapping("/ongoing")
    public ResponseEntity<List<FragmentCollection>> getOngoingCollections() {
        List<FragmentCollection> collections = gameService.getOngoingCollections();
        return ResponseEntity.ok(collections);
    }

    @DeleteMapping("/reset")
    public ResponseEntity<Void> resetGame() {
        gameService.resetGame();
        return ResponseEntity.ok().build();
    }

    @GetMapping("/tools")
    public ResponseEntity<List<Tool>> getTools() {
        GameState gameState = gameService.getOrCreateGameState();
        List<Tool> tools = toolService.getPlayerTools(gameState.getId());
        return ResponseEntity.ok(tools);
    }

    @PostMapping("/tools/unlock")
    public ResponseEntity<Map<String, Object>> unlockTool(@RequestParam String type) {
        GameState gameState = gameService.getOrCreateGameState();
        ToolType toolType = ToolType.valueOf(type.toUpperCase());
        Map<String, Object> result = toolService.unlockTool(gameState.getId(), toolType);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/tools/equip")
    public ResponseEntity<Map<String, Object>> equipTool(@RequestParam(required = false) String type) {
        GameState gameState = gameService.getOrCreateGameState();
        
        if (type == null || type.equalsIgnoreCase("null") || type.trim().isEmpty()) {
            Map<String, Object> result = toolService.unequipTool(gameState.getId());
            return ResponseEntity.ok(result);
        }
        
        ToolType toolType = ToolType.valueOf(type.toUpperCase());
        Map<String, Object> result = toolService.equipTool(gameState.getId(), toolType);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/tools/unequip")
    public ResponseEntity<Map<String, Object>> unequipTool() {
        GameState gameState = gameService.getOrCreateGameState();
        Map<String, Object> result = toolService.unequipTool(gameState.getId());
        return ResponseEntity.ok(result);
    }

    @PostMapping("/tools/upgrade")
    public ResponseEntity<Map<String, Object>> upgradeTool(@RequestParam String type) {
        GameState gameState = gameService.getOrCreateGameState();
        ToolType toolType = ToolType.valueOf(type.toUpperCase());
        Map<String, Object> result = toolService.upgradeTool(gameState.getId(), toolType);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/tools/repair")
    public ResponseEntity<Map<String, Object>> repairTool(@RequestParam String type) {
        GameState gameState = gameService.getOrCreateGameState();
        ToolType toolType = ToolType.valueOf(type.toUpperCase());
        Map<String, Object> result = toolService.repairTool(gameState.getId(), toolType);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/explore")
    public ResponseEntity<Map<String, Object>> explore(
            @RequestParam int x, 
            @RequestParam int y,
            @RequestParam(required = false, defaultValue = "1") int depthLevel) {
        GameState gameState = gameService.getOrCreateGameState();
        Map<String, Object> result = explorationService.explorePosition(
            gameState.getId(), x, y, depthLevel);
        
        if ((boolean) result.getOrDefault("success", false)) {
            gameState.setCurrentExplorationX(x);
            gameState.setCurrentExplorationY(y);
            gameState.setExplorationDepthLevel(depthLevel);
            gameService.gameStateRepository.save(gameState);
        }
        
        return ResponseEntity.ok(result);
    }

    @PostMapping("/explore/mine")
    public ResponseEntity<Map<String, Object>> minePosition(
            @RequestParam int x, 
            @RequestParam int y,
            @RequestParam(required = false, defaultValue = "1") int depthLevel) {
        GameState gameState = gameService.getOrCreateGameState();
        Map<String, Object> result = explorationService.minePosition(
            gameState.getId(), x, y, depthLevel);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/explore/status")
    public ResponseEntity<Map<String, Object>> getExplorationStatus(
            @RequestParam(required = false, defaultValue = "1") int depthLevel) {
        GameState gameState = gameService.getOrCreateGameState();
        Map<String, Object> result = explorationService.getExplorationStatus(
            gameState.getId(), depthLevel);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/explore/tiles")
    public ResponseEntity<List<ExploredTile>> getExploredTiles(
            @RequestParam(required = false, defaultValue = "1") int depthLevel) {
        GameState gameState = gameService.getOrCreateGameState();
        List<ExploredTile> tiles = explorationService.getExploredTiles(
            gameState.getId(), depthLevel);
        return ResponseEntity.ok(tiles);
    }

    @PostMapping("/combinations/attempt")
    public ResponseEntity<Map<String, Object>> attemptCombination(@RequestBody List<Long> artifactIds) {
        GameState gameState = gameService.getOrCreateGameState();
        Map<String, Object> result = artifactCombinationService.attemptCombination(
            gameState.getId(), artifactIds);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/combinations/rules")
    public ResponseEntity<List<CombinationRule>> getCombinationRules(
            @RequestParam(required = false, defaultValue = "false") boolean includeHidden) {
        List<CombinationRule> rules = artifactCombinationService.getAvailableRules(includeHidden);
        return ResponseEntity.ok(rules);
    }

    @GetMapping("/combinations/rules/for-artifact")
    public ResponseEntity<List<CombinationRule>> getRulesForArtifact(@RequestParam Long artifactId) {
        List<CombinationRule> rules = artifactCombinationService.getRulesForArtifact(artifactId);
        return ResponseEntity.ok(rules);
    }

    @GetMapping("/combinations/history")
    public ResponseEntity<List<Map<String, Object>>> getCombinationHistory() {
        GameState gameState = gameService.getOrCreateGameState();
        List<Map<String, Object>> history = artifactCombinationService.getPlayerCombinations(
            gameState.getId());
        return ResponseEntity.ok(history);
    }

    @GetMapping("/clues")
    public ResponseEntity<List<ClueProgress>> getClues() {
        GameState gameState = gameService.getOrCreateGameState();
        List<ClueProgress> progress = civilizationClueService.getPlayerProgress(gameState.getId());
        return ResponseEntity.ok(progress);
    }

    @GetMapping("/clues/summary")
    public ResponseEntity<Map<String, Object>> getClueSummary() {
        GameState gameState = gameService.getOrCreateGameState();
        Map<String, Object> summary = civilizationClueService.getProgressSummary(gameState.getId());
        return ResponseEntity.ok(summary);
    }

    @PostMapping("/clues/check")
    public ResponseEntity<Map<String, Object>> checkClues() {
        GameState gameState = gameService.getOrCreateGameState();
        Map<String, Object> result = civilizationClueService.checkAndUnlockClues(gameState.getId());
        return ResponseEntity.ok(result);
    }
}
