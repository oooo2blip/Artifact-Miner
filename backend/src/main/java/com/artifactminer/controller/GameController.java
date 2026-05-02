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
        
        Map<String, Object> result = new HashMap<>();
        result.put("mineralCount", gameState.getMineralCount());
        result.put("upgradeLevel", gameState.getUpgradeLevel());
        result.put("totalDigs", gameState.getTotalDigs());
        result.put("artifactsCollected", gameState.getArtifactsCollected());
        result.put("upgradeCost", gameService.getUpgradeCost(gameState.getUpgradeLevel()));
        result.put("collectedArtifacts", collectedArtifacts);
        result.put("ongoingCollections", ongoingCollections);
        
        return ResponseEntity.ok(result);
    }

    @PostMapping("/dig")
    public ResponseEntity<DigResult> dig() {
        DigResult result = gameService.dig();
        return ResponseEntity.ok(result);
    }

    @PostMapping("/upgrade")
    public ResponseEntity<Map<String, Object>> upgrade() {
        Map<String, Object> result = gameService.upgrade();
        return ResponseEntity.ok(result);
    }

    @GetMapping("/artifacts")
    public ResponseEntity<List<ArtifactDefinition>> getAllArtifacts() {
        List<ArtifactDefinition> artifacts = gameService.getAllArtifactDefinitions();
        return ResponseEntity.ok(artifacts);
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
