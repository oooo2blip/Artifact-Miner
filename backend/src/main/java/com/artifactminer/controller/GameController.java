package com.artifactminer.controller;

import com.artifactminer.model.*;
import com.artifactminer.service.GameService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = {"http://localhost:5173", "http://127.0.0.1:5173"})
public class GameController {

    @Autowired
    private GameService gameService;

    @GetMapping("/state")
    public ResponseEntity<Map<String, Object>> getGameState() {
        GameState gameState = gameService.getOrCreateGameState();
        
        List<CollectedArtifact> collectedArtifacts = gameService.getCollectedArtifacts();
        List<FragmentCollection> ongoingCollections = gameService.getOngoingCollections();
        List<Stratum> strata = gameService.getAllStrata();
        List<UpgradeBranch> upgradeBranches = gameService.getUpgradeBranches(gameState);
        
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
        
        Map<String, Object> result = new HashMap<>();
        result.put("allArtifacts", allArtifacts);
        result.put("collectedIds", collectedMap.keySet());
        result.put("totalCount", allArtifacts.size());
        result.put("collectedCount", collected.size());
        result.put("completionRate", allArtifacts.isEmpty() ? 0 : (double) collected.size() / allArtifacts.size());
        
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
}
