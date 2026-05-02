package com.artifactminer.service;

import com.artifactminer.model.*;
import com.artifactminer.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class CivilizationClueService {
    
    @Autowired
    private CivilizationClueRepository clueRepository;
    
    @Autowired
    private ClueProgressRepository progressRepository;
    
    @Autowired
    private CollectedArtifactRepository collectedArtifactRepository;
    
    @Autowired
    private ArtifactDefinitionRepository artifactDefinitionRepository;

    @Transactional
    public void initializeCluesAndProgress(Long gameStateId) {
        if (clueRepository.count() > 0) {
            return;
        }
        
        List<ArtifactDefinition> artifacts = artifactDefinitionRepository.findAll();
        
        List<CivilizationClue> clues = createDefaultClues(artifacts);
        
        for (CivilizationClue clue : clues) {
            clueRepository.save(clue);
            
            ClueProgress progress = new ClueProgress(gameStateId, clue);
            progressRepository.save(progress);
        }
    }

    private List<CivilizationClue> createDefaultClues(List<ArtifactDefinition> artifacts) {
        List<CivilizationClue> clues = new ArrayList<>();
        
        CivilizationClue clue1 = new CivilizationClue(
            "CLUE_FIRST_CIV",
            "最初的文明",
            "探索第一批古老文明的遗迹，了解他们的起源",
            "远古时期，一支神秘的文明在地下深处建立了他们的王国。他们掌握了非凡的技术，能够在黑暗中创造光明...",
            1
        );
        clue1.setCivilizationEra("远古纪元");
        clue1.setTheme("起源");
        clues.add(clue1);
        
        CivilizationClue clue2 = new CivilizationClue(
            "CLUE_GOLDEN_AGE",
            "黄金时代",
            "发现这个文明鼎盛时期的辉煌成就",
            "在黄金时代，他们的技术达到了巅峰。他们能够塑造岩石，控制矿脉，甚至可以与地下深处的神秘力量交流...",
            2
        );
        clue2.setCivilizationEra("黄金纪元");
        clue2.setTheme("繁荣");
        clues.add(clue2);
        
        CivilizationClue clue3 = new CivilizationClue(
            "CLUE_FALL",
            "陨落之谜",
            "揭开这个文明走向衰落的真相",
            "没有人知道为什么一个如此强大的文明会突然消失。有人说他们发现了不该知道的秘密，有人说他们被某种力量吞噬...",
            3
        );
        clue3.setCivilizationEra("陨落纪元");
        clue3.setTheme("衰落");
        clues.add(clue3);
        
        CivilizationClue clue4 = new CivilizationClue(
            "CLUE_LEGACY",
            "遗留之物",
            "寻找他们留下的最后希望",
            "在他们消失之前，他们留下了一些遗物。这些遗物承载着他们的知识、智慧，以及一个尚未实现的愿望...",
            4
        );
        clue4.setCivilizationEra("遗落纪元");
        clue4.setTheme("希望");
        clues.add(clue4);
        
        CivilizationClue clue5 = new CivilizationClue(
            "CLUE_TRUTH",
            "终极真相",
            "发现地下文明的终极秘密",
            "当所有线索汇聚在一起，真相终将浮出水面。这个文明的命运、地下世界的秘密、以及你作为挖掘者的使命，都将在此刻揭晓...",
            5
        );
        clue5.setCivilizationEra("真相纪元");
        clue5.setTheme("真相");
        clues.add(clue5);
        
        int artifactsPerClue = Math.max(1, artifacts.size() / clues.size());
        for (int i = 0; i < clues.size() && i * artifactsPerClue < artifacts.size(); i++) {
            CivilizationClue clue = clues.get(i);
            int startIdx = i * artifactsPerClue;
            int endIdx = Math.min(startIdx + Math.max(1, artifactsPerClue), artifacts.size());
            
            for (int j = startIdx; j < endIdx; j++) {
                ClueArtifactRequirement req = new ClueArtifactRequirement(clue, artifacts.get(j), j - startIdx);
                clue.addArtifactRequirement(req);
            }
        }
        
        return clues;
    }

    @Transactional
    public Map<String, Object> checkAndUnlockClues(Long gameStateId) {
        Map<String, Object> result = new HashMap<>();
        List<Map<String, Object>> newlyUnlocked = new ArrayList<>();
        
        List<CollectedArtifact> playerArtifacts = collectedArtifactRepository.findAll();
        Set<Long> playerArtifactIds = new HashSet<>();
        for (CollectedArtifact ca : playerArtifacts) {
            playerArtifactIds.add(ca.getArtifactDefinition().getId());
        }
        
        List<ClueProgress> progressList = progressRepository.findByGameStateIdOrderByClue_SortOrderAsc(gameStateId);
        
        for (ClueProgress progress : progressList) {
            if (progress.getIsUnlocked()) {
                continue;
            }
            
            CivilizationClue clue = progress.getClue();
            List<ClueArtifactRequirement> requirements = clue.getArtifactRequirements();
            
            int collected = 0;
            for (ClueArtifactRequirement req : requirements) {
                if (playerArtifactIds.contains(req.getArtifact().getId())) {
                    collected++;
                }
            }
            
            progress.setCollectedArtifactsCount(collected);
            progress.setTotalRequirementsCount(requirements.size());
            
            if (collected >= requirements.size() && requirements.size() > 0) {
                progress.setIsUnlocked(true);
                
                Map<String, Object> unlockInfo = new HashMap<>();
                unlockInfo.put("clueCode", clue.getClueCode());
                unlockInfo.put("clueName", clue.getClueName());
                unlockInfo.put("storyFragment", clue.getStoryFragment());
                unlockInfo.put("unlockedAt", progress.getUnlockedAt());
                newlyUnlocked.add(unlockInfo);
            }
            
            progressRepository.save(progress);
        }
        
        result.put("newlyUnlocked", newlyUnlocked);
        result.put("totalUnlocked", progressRepository.countByGameStateIdAndIsUnlockedTrue(gameStateId));
        result.put("totalClues", progressRepository.countByGameStateId(gameStateId));
        
        return result;
    }

    public List<ClueProgress> getPlayerProgress(Long gameStateId) {
        return progressRepository.findByGameStateIdOrderByClue_SortOrderAsc(gameStateId);
    }

    public Map<String, Object> getProgressSummary(Long gameStateId) {
        Map<String, Object> summary = new HashMap<>();
        
        long total = progressRepository.countByGameStateId(gameStateId);
        long unlocked = progressRepository.countByGameStateIdAndIsUnlockedTrue(gameStateId);
        
        summary.put("totalClues", total);
        summary.put("unlockedClues", unlocked);
        summary.put("completionRate", total > 0 ? (double) unlocked / total * 100 : 0);
        
        List<ClueProgress> unlockedProgress = 
            progressRepository.findByGameStateIdAndIsUnlockedTrueOrderByClue_SortOrderAsc(gameStateId);
        
        List<Map<String, Object>> unlockedClues = new ArrayList<>();
        for (ClueProgress progress : unlockedProgress) {
            CivilizationClue clue = progress.getClue();
            Map<String, Object> item = new HashMap<>();
            item.put("clueCode", clue.getClueCode());
            item.put("clueName", clue.getClueName());
            item.put("storyFragment", clue.getStoryFragment());
            item.put("civilizationEra", clue.getCivilizationEra());
            item.put("theme", clue.getTheme());
            item.put("unlockedAt", progress.getUnlockedAt());
            unlockedClues.add(item);
        }
        summary.put("unlockedClues", unlockedClues);
        
        return summary;
    }

    public List<CivilizationClue> getAllClues() {
        return clueRepository.findAllByOrderBySortOrderAsc();
    }
}
