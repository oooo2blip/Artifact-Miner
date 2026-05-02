package com.artifactminer.service;

import com.artifactminer.model.*;
import com.artifactminer.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class GameService {

    @Autowired
    private GameStateRepository gameStateRepository;

    @Autowired
    private ArtifactDefinitionRepository artifactDefinitionRepository;

    @Autowired
    private FragmentCollectionRepository fragmentCollectionRepository;

    @Autowired
    private CollectedArtifactRepository collectedArtifactRepository;

    private final Random random = new Random();

    @Transactional
    public GameState getOrCreateGameState() {
        return gameStateRepository.findAll().stream().findFirst().orElseGet(() -> {
            GameState newState = new GameState();
            return gameStateRepository.save(newState);
        });
    }

    @Transactional
    public DigResult dig() {
        GameState gameState = getOrCreateGameState();
        gameState.incrementTotalDigs();
        gameStateRepository.save(gameState);

        double[] probabilities = getProbabilities(gameState.getUpgradeLevel());
        double roll = random.nextDouble();

        double cumulative = 0.0;
        cumulative += probabilities[0];
        if (roll < cumulative) {
            return generateMineralResult(gameState);
        }

        cumulative += probabilities[1];
        if (roll < cumulative) {
            return generateFragmentResult(gameState);
        }

        cumulative += probabilities[2];
        if (roll < cumulative) {
            return generateEmptyResult();
        }

        return generateMineralResult(gameState);
    }

    private double[] getProbabilities(int upgradeLevel) {
        double baseMineralProb = 0.45;
        double baseFragmentProb = 0.30;
        double baseEmptyProb = 0.25;

        double fragmentBonus = Math.min(0.15, upgradeLevel * 0.02);
        double emptyReduction = Math.min(0.15, upgradeLevel * 0.02);

        double[] result = new double[3];
        result[0] = baseMineralProb;
        result[1] = baseFragmentProb + fragmentBonus;
        result[2] = baseEmptyProb - emptyReduction;

        double total = result[0] + result[1] + result[2];
        if (total > 0) {
            result[0] /= total;
            result[1] /= total;
            result[2] /= total;
        }

        return result;
    }

    private DigResult generateMineralResult(GameState gameState) {
        int baseAmount = random.nextInt(5) + 1;
        int bonusAmount = random.nextInt(gameState.getUpgradeLevel() + 1);
        int totalMinerals = baseAmount + bonusAmount;

        gameState.addMinerals(totalMinerals);
        gameStateRepository.save(gameState);

        DigResult result = new DigResult(DigResult.DigResultType.MINERAL, totalMinerals);
        result.setMessage("挖到了 " + totalMinerals + " 个矿物！");
        return result;
    }

    private DigResult generateFragmentResult(GameState gameState) {
        ArtifactDefinition.Rarity rarity = selectRarity(gameState.getUpgradeLevel());
        List<ArtifactDefinition> artifacts = artifactDefinitionRepository.findByRarity(rarity);

        if (artifacts.isEmpty()) {
            return generateMineralResult(gameState);
        }

        ArtifactDefinition selectedArtifact = artifacts.get(random.nextInt(artifacts.size()));

        Optional<FragmentCollection> existingCollection = fragmentCollectionRepository.findByArtifactDefinition_Id(selectedArtifact.getId());
        FragmentCollection collection;

        if (existingCollection.isPresent()) {
            collection = existingCollection.get();
            if (collection.getIsCompleted()) {
                gameState.addMinerals(5);
                gameStateRepository.save(gameState);
                DigResult result = new DigResult(DigResult.DigResultType.MINERAL, 5);
                result.setMessage("获得重复碎片，转化为 5 个矿物！");
                return result;
            }
        } else {
            collection = new FragmentCollection(selectedArtifact);
        }

        collection.addFragment();
        fragmentCollectionRepository.save(collection);

        if (collection.canSynthesize()) {
            return synthesizeArtifact(gameState, collection, selectedArtifact);
        }

        DigResult result = new DigResult(
            DigResult.DigResultType.FRAGMENT,
            selectedArtifact,
            collection.getFragmentsCollected(),
            selectedArtifact.getFragmentsRequired()
        );
        result.setMessage("获得了「" + selectedArtifact.getName() + "」碎片！(" + 
            collection.getFragmentsCollected() + "/" + selectedArtifact.getFragmentsRequired() + ")");
        return result;
    }

    private ArtifactDefinition.Rarity selectRarity(int upgradeLevel) {
        double[] rarityWeights = getRarityWeights(upgradeLevel);
        double roll = random.nextDouble();
        double cumulative = 0.0;

        ArtifactDefinition.Rarity[] rarities = ArtifactDefinition.Rarity.values();
        for (int i = 0; i < rarities.length; i++) {
            cumulative += rarityWeights[i];
            if (roll < cumulative) {
                return rarities[i];
            }
        }

        return ArtifactDefinition.Rarity.COMMON;
    }

    private double[] getRarityWeights(int upgradeLevel) {
        double common = 0.45 - (upgradeLevel * 0.02);
        double uncommon = 0.30;
        double rare = 0.15 + (upgradeLevel * 0.01);
        double epic = 0.08 + (upgradeLevel * 0.005);
        double legendary = 0.02 + (upgradeLevel * 0.005);

        common = Math.max(0.20, common);
        rare = Math.min(0.35, rare);
        epic = Math.min(0.20, epic);
        legendary = Math.min(0.15, legendary);

        double total = common + uncommon + rare + epic + legendary;
        return new double[]{
            common / total,
            uncommon / total,
            rare / total,
            epic / total,
            legendary / total
        };
    }

    private DigResult synthesizeArtifact(GameState gameState, FragmentCollection collection, 
                                         ArtifactDefinition artifact) {
        collection.setIsCompleted(true);
        fragmentCollectionRepository.save(collection);

        CollectedArtifact collectedArtifact = new CollectedArtifact(artifact);
        collectedArtifactRepository.save(collectedArtifact);

        gameState.incrementArtifactsCollected();
        gameStateRepository.save(gameState);

        DigResult result = new DigResult(DigResult.DigResultType.SYNTHESIZED, artifact, 
            artifact.getFragmentsRequired(), artifact.getFragmentsRequired());
        result.setArtifactSynthesized(true);
        result.setSynthesizedArtifact(artifact);
        result.setMessage("🎉 恭喜！集齐碎片合成了「" + artifact.getName() + "」！");
        return result;
    }

    private DigResult generateEmptyResult() {
        DigResult result = new DigResult(DigResult.DigResultType.EMPTY, "什么都没有挖到...");
        return result;
    }

    @Transactional
    public Map<String, Object> upgrade() {
        GameState gameState = getOrCreateGameState();
        int cost = getUpgradeCost(gameState.getUpgradeLevel());

        Map<String, Object> result = new HashMap<>();
        result.put("success", false);

        if (gameState.getMineralCount() < cost) {
            result.put("message", "矿物不足，需要 " + cost + " 个矿物");
            result.put("cost", cost);
            return result;
        }

        gameState.subtractMinerals(cost);
        gameState.incrementUpgradeLevel();
        gameStateRepository.save(gameState);

        result.put("success", true);
        result.put("message", "升级成功！当前等级: " + gameState.getUpgradeLevel());
        result.put("newLevel", gameState.getUpgradeLevel());
        result.put("nextCost", getUpgradeCost(gameState.getUpgradeLevel()));
        return result;
    }

    public int getUpgradeCost(int currentLevel) {
        return (int) (10 * Math.pow(1.5, currentLevel - 1));
    }

    public List<CollectedArtifact> getCollectedArtifacts() {
        return collectedArtifactRepository.findAllByOrderByCollectedAtDesc();
    }

    public List<FragmentCollection> getOngoingCollections() {
        return fragmentCollectionRepository.findByIsCompletedFalse();
    }

    public List<ArtifactDefinition> getAllArtifactDefinitions() {
        return artifactDefinitionRepository.findAll();
    }

    @Transactional
    public void resetGame() {
        collectedArtifactRepository.deleteAll();
        fragmentCollectionRepository.deleteAll();
        gameStateRepository.deleteAll();
    }
}
