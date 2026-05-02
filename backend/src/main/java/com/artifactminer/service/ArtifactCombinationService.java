package com.artifactminer.service;

import com.artifactminer.model.*;
import com.artifactminer.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class ArtifactCombinationService {
    
    @Autowired
    private CombinationRuleRepository combinationRuleRepository;
    
    @Autowired
    private ArtifactCombinationRepository artifactCombinationRepository;
    
    @Autowired
    private CollectedArtifactRepository collectedArtifactRepository;
    
    @Autowired
    private FragmentCollectionRepository fragmentCollectionRepository;
    
    @Autowired
    private ArtifactDefinitionRepository artifactDefinitionRepository;

    @Transactional
    public Map<String, Object> attemptCombination(Long gameStateId, List<Long> artifactIds) {
        Map<String, Object> result = new HashMap<>();
        
        if (artifactIds == null || artifactIds.isEmpty() || artifactIds.size() > 3) {
            result.put("success", false);
            result.put("message", "无效的组合：需要1-3个遗物");
            return result;
        }
        
        List<CollectedArtifact> playerArtifacts = collectedArtifactRepository.findAll();
        Set<Long> playerArtifactDefinitionIds = new HashSet<>();
        Map<Long, Integer> artifactCount = new HashMap<>();
        
        for (CollectedArtifact ca : playerArtifacts) {
            Long defId = ca.getArtifactDefinition().getId();
            playerArtifactDefinitionIds.add(defId);
            artifactCount.put(defId, artifactCount.getOrDefault(defId, 0) + 1);
        }
        
        for (Long inputId : artifactIds) {
            if (!playerArtifactDefinitionIds.contains(inputId)) {
                result.put("success", false);
                result.put("message", "未拥有所需遗物");
                return result;
            }
        }
        
        List<CombinationRule> matchingRules = findMatchingRules(artifactIds);
        
        if (matchingRules.isEmpty()) {
            result.put("success", false);
            result.put("message", "没有找到匹配的组合规则");
            return result;
        }
        
        CombinationRule bestRule = selectBestRule(matchingRules, artifactIds);
        
        if (bestRule.getIsHidden() && !hasDiscoveredRule(gameStateId, bestRule)) {
            result.put("success", false);
            result.put("message", "未知的组合方式...");
            result.put("hint", "提示：尝试不同的遗物组合可能会发现新配方");
            return result;
        }
        
        return executeCombination(gameStateId, bestRule, artifactIds);
    }

    private List<CombinationRule> findMatchingRules(List<Long> artifactIds) {
        if (artifactIds.size() == 1) {
            return combinationRuleRepository.findByAnyInputArtifact(artifactIds.get(0));
        } else if (artifactIds.size() == 2) {
            return combinationRuleRepository.findByTwoInputs(artifactIds.get(0), artifactIds.get(1));
        } else {
            return combinationRuleRepository.findByThreeInputs(
                artifactIds.get(0), artifactIds.get(1), artifactIds.get(2));
        }
    }

    private CombinationRule selectBestRule(List<CombinationRule> rules, List<Long> artifactIds) {
        for (CombinationRule rule : rules) {
            if (matchesRule(rule, artifactIds)) {
                return rule;
            }
        }
        return rules.get(0);
    }

    private boolean matchesRule(CombinationRule rule, List<Long> artifactIds) {
        Set<Long> ruleInputs = new HashSet<>();
        ruleInputs.add(rule.getInputArtifact1().getId());
        if (rule.hasSecondInput()) {
            ruleInputs.add(rule.getInputArtifact2().getId());
        }
        if (rule.hasThirdInput()) {
            ruleInputs.add(rule.getInputArtifact3().getId());
        }
        
        Set<Long> playerInputs = new HashSet<>(artifactIds);
        
        return ruleInputs.equals(playerInputs);
    }

    private boolean hasDiscoveredRule(Long gameStateId, CombinationRule rule) {
        return artifactCombinationRepository.existsByGameStateIdAndCombinationRuleId(gameStateId, rule.getId());
    }

    @Transactional
    private Map<String, Object> executeCombination(Long gameStateId, CombinationRule rule, List<Long> artifactIds) {
        Map<String, Object> result = new HashMap<>();
        
        List<CollectedArtifact> playerArtifacts = collectedArtifactRepository.findAll();
        List<CollectedArtifact> toRemove = new ArrayList<>();
        
        for (Long inputId : artifactIds) {
            for (CollectedArtifact ca : playerArtifacts) {
                if (ca.getArtifactDefinition().getId().equals(inputId) && !toRemove.contains(ca)) {
                    toRemove.add(ca);
                    break;
                }
            }
        }
        
        collectedArtifactRepository.deleteAll(toRemove);
        
        ArtifactDefinition outputArtifact = rule.getOutputArtifact();
        
        CollectedArtifact newArtifact = new CollectedArtifact(outputArtifact);
        collectedArtifactRepository.save(newArtifact);
        
        ArtifactCombination combination = new ArtifactCombination(rule, gameStateId);
        artifactCombinationRepository.save(combination);
        
        result.put("success", true);
        result.put("message", "组合成功！获得了「" + outputArtifact.getName() + "」！");
        result.put("outputArtifact", outputArtifact);
        result.put("ruleName", rule.getRuleName());
        result.put("isNewDiscovery", !hasDiscoveredRule(gameStateId, rule));
        
        return result;
    }

    public List<CombinationRule> getAvailableRules(boolean includeHidden) {
        if (includeHidden) {
            return combinationRuleRepository.findByIsActiveTrueOrderBySortOrderAsc();
        }
        return combinationRuleRepository.findByIsActiveTrueAndIsHiddenFalseOrderBySortOrderAsc();
    }

    public List<Map<String, Object>> getPlayerCombinations(Long gameStateId) {
        List<ArtifactCombination> combinations = 
            artifactCombinationRepository.findByGameStateIdOrderByCombinedAtDesc(gameStateId);
        
        List<Map<String, Object>> result = new ArrayList<>();
        for (ArtifactCombination combo : combinations) {
            Map<String, Object> item = new HashMap<>();
            CombinationRule rule = combo.getCombinationRule();
            item.put("ruleName", rule.getRuleName());
            item.put("outputArtifact", rule.getOutputArtifact());
            item.put("combinedAt", combo.getCombinedAt());
            result.add(item);
        }
        
        return result;
    }

    public List<CombinationRule> getRulesForArtifact(Long artifactId) {
        return combinationRuleRepository.findByAnyInputArtifact(artifactId);
    }

    @Transactional
    public void initializeDefaultRules() {
        if (combinationRuleRepository.count() > 0) {
            return;
        }
        
        List<ArtifactDefinition> artifacts = artifactDefinitionRepository.findAll();
        if (artifacts.size() < 3) {
            return;
        }
        
        Map<String, ArtifactDefinition> artifactMap = new HashMap<>();
        for (ArtifactDefinition a : artifacts) {
            artifactMap.put(a.getName(), a);
        }
    }
}
