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

    @Autowired
    private StratumRepository stratumRepository;

    @Autowired
    private EventStateRepository eventStateRepository;

    @Autowired
    private ToolService toolService;

    @Autowired
    private ExplorationService explorationService;

    @Autowired
    private CivilizationClueService civilizationClueService;

    @Autowired
    private ArtifactCombinationService artifactCombinationService;

    private final Random random = new Random();
    private final EventConfig eventConfig = new EventConfig();
    private final int MAX_UPGRADE_LEVEL = 10;

    @Transactional
    public void initializeStrata() {
        if (stratumRepository.count() > 0) {
            return;
        }

        Stratum surface = new Stratum();
        surface.setName("表层");
        surface.setCode("SURFACE");
        surface.setDepthLevel(1);
        surface.setUnlockCost(0);
        surface.setDescription("地表附近的浅层土壤，适合新手挖掘者");
        surface.setMineralMin(1);
        surface.setMineralMax(3);
        surface.setMineralProb(0.50);
        surface.setFragmentProb(0.25);
        surface.setEmptyProb(0.25);
        surface.setRarityBonus(0.0);
        surface.setIsLocked(false);
        stratumRepository.save(surface);

        Stratum normal = new Stratum();
        normal.setName("普通矿层");
        normal.setCode("NORMAL");
        normal.setDepthLevel(2);
        normal.setUnlockCost(50);
        normal.setDescription("蕴藏着丰富矿物的常规矿脉");
        normal.setMineralMin(2);
        normal.setMineralMax(6);
        normal.setMineralProb(0.45);
        normal.setFragmentProb(0.30);
        normal.setEmptyProb(0.25);
        normal.setRarityBonus(0.05);
        normal.setIsLocked(true);
        stratumRepository.save(normal);

        Stratum ancient = new Stratum();
        ancient.setName("古代层");
        ancient.setCode("ANCIENT");
        ancient.setDepthLevel(3);
        ancient.setUnlockCost(200);
        ancient.setDescription("远古文明的遗迹层，充满神秘的遗物碎片");
        ancient.setMineralMin(3);
        ancient.setMineralMax(8);
        ancient.setMineralProb(0.40);
        ancient.setFragmentProb(0.35);
        ancient.setEmptyProb(0.25);
        ancient.setRarityBonus(0.15);
        ancient.setIsLocked(true);
        stratumRepository.save(ancient);

        Stratum abyss = new Stratum();
        abyss.setName("深渊层");
        abyss.setCode("ABYSS");
        abyss.setDepthLevel(4);
        abyss.setUnlockCost(500);
        abyss.setDescription("最深处的神秘地层，传说级遗物的埋藏地");
        abyss.setMineralMin(5);
        abyss.setMineralMax(12);
        abyss.setMineralProb(0.35);
        abyss.setFragmentProb(0.40);
        abyss.setEmptyProb(0.25);
        abyss.setRarityBonus(0.30);
        abyss.setIsLocked(true);
        stratumRepository.save(abyss);
    }

    @Transactional
    public GameState getOrCreateGameState() {
        initializeStrata();
        GameState gameState = gameStateRepository.findAll().stream().findFirst().orElseGet(() -> {
            GameState newState = new GameState();
            newState.setWorldSeed(System.currentTimeMillis());
            return gameStateRepository.save(newState);
        });

        toolService.initializeTools(gameState.getId());
        civilizationClueService.initializeCluesAndProgress(gameState.getId());
        
        return gameState;
    }

    @Transactional
    public DigResult dig(String depthCode) {
        GameState gameState = getOrCreateGameState();
        gameState.incrementTotalDigs();
        gameStateRepository.save(gameState);

        Map<String, Double> toolMultipliers = toolService.getEquippedToolMultipliers(gameState.getId());
        boolean toolUsed = toolService.useEquippedTool(gameState.getId());

        Stratum currentStratum = getCurrentStratum(gameState);
        DigDepth depth = DigDepth.fromCode(depthCode);

        DigResult eventResult = tryTriggerEvent(gameState, currentStratum, depth, toolMultipliers);
        if (eventResult != null) {
            return eventResult;
        }

        double[] probabilities = getProbabilities(gameState, currentStratum, depth, toolMultipliers);
        double roll = random.nextDouble();

        double cumulative = 0.0;
        cumulative += probabilities[0];
        if (roll < cumulative) {
            return generateMineralResult(gameState, currentStratum, depth, toolMultipliers);
        }

        cumulative += probabilities[1];
        if (roll < cumulative) {
            return generateFragmentResult(gameState, currentStratum, depth, toolMultipliers);
        }

        return generateEmptyResult(currentStratum, depth);
    }

    private Stratum getCurrentStratum(GameState gameState) {
        return stratumRepository.findByCode(gameState.getCurrentStratum())
            .orElseGet(() -> stratumRepository.findByDepthLevel(1).orElseThrow());
    }

    private double[] getProbabilities(GameState gameState, Stratum stratum, DigDepth depth, 
                                       Map<String, Double> toolMultipliers) {
        double baseMineralProb = stratum.getMineralProb();
        double baseFragmentProb = stratum.getFragmentProb();
        double baseEmptyProb = stratum.getEmptyProb();

        int rarityLevel = gameState.getRarityLevel();
        double fragmentBonus = Math.min(0.20, rarityLevel * 0.02);

        int stabilityLevel = gameState.getStabilityLevel();
        double emptyReduction = Math.min(0.15, stabilityLevel * 0.02);

        double mineralToolBonus = toolMultipliers.getOrDefault("mineral", 1.0) - 1.0;
        double fragmentToolBonus = toolMultipliers.getOrDefault("fragment", 1.0) - 1.0;

        double[] result = new double[3];
        result[0] = baseMineralProb + mineralToolBonus * 0.1;
        result[1] = baseFragmentProb + fragmentBonus + fragmentToolBonus * 0.1;
        result[2] = baseEmptyProb - emptyReduction;

        result[0] = Math.max(0.1, result[0]);
        result[1] = Math.max(0.1, result[1]);
        result[2] = Math.max(0.05, result[2]);

        double total = result[0] + result[1] + result[2];
        if (total > 0) {
            result[0] /= total;
            result[1] /= total;
            result[2] /= total;
        }

        return result;
    }

    private DigResult tryTriggerEvent(GameState gameState, Stratum stratum, DigDepth depth,
                                        Map<String, Double> toolMultipliers) {
        double eventProb = eventConfig.getEventProbability() + depth.getRiskProbability();
        
        int stabilityLevel = gameState.getStabilityLevel();
        eventProb = eventProb * (1.0 - stabilityLevel * 0.05);
        eventProb = Math.max(0.03, eventProb);

        if (random.nextDouble() > eventProb) {
            return null;
        }

        return generateEventResult(gameState, stratum, depth);
    }

    private DigResult generateEventResult(GameState gameState, Stratum stratum, DigDepth depth) {
        double roll = random.nextDouble();
        double cumulative = 0.0;

        DigEvent event = new DigEvent();

        cumulative += eventConfig.getCollapseProb();
        if (roll < cumulative) {
            event.setType(DigEvent.DigEventType.CAVE_COLLAPSE);
            event.setName("空洞塌陷");
            int loss = random.nextInt(5) + 3;
            gameState.subtractMinerals(loss);
            event.setMineralChange(-loss);
            event.setMessage("⚠️ 洞穴突然塌陷！损失了 " + loss + " 个矿物");
        } else {
            cumulative += eventConfig.getEchoProb();
            if (roll < cumulative) {
                event.setType(DigEvent.DigEventType.ANCIENT_ECHO);
                event.setName("古代残响");
                int bonus = random.nextInt(10) + 5;
                gameState.addMinerals(bonus);
                event.setMineralChange(bonus);
                event.setMessage("✨ 远古之声回荡！获得 " + bonus + " 个额外碎片转化的矿物");
            } else {
                cumulative += eventConfig.getRelicProb();
                if (roll < cumulative) {
                    event.setType(DigEvent.DigEventType.RARE_RELIC_FIND);
                    event.setName("稀有遗物发现");
                    ArtifactDefinition artifact = getRandomRareArtifact();
                    if (artifact != null && !isArtifactCollected(artifact)) {
                        CollectedArtifact collected = new CollectedArtifact(artifact);
                        collectedArtifactRepository.save(collected);
                        gameState.incrementArtifactsCollected();
                        event.setDirectArtifact(artifact);
                        event.setMessage("🏺 惊世发现！直接获得了完整遗物「" + artifact.getName() + "」！");
                        
                        civilizationClueService.checkAndUnlockClues(gameState.getId());
                    } else {
                        int bonus = random.nextInt(15) + 10;
                        gameState.addMinerals(bonus);
                        event.setMineralChange(bonus);
                        event.setMessage("💎 发现了罕见的矿脉，获得 " + bonus + " 个矿物！");
                    }
                } else {
                    cumulative += eventConfig.getGeodeProb();
                    if (roll < cumulative) {
                        event.setType(DigEvent.DigEventType.GEODE_DISCOVERY);
                        event.setName("晶洞发现");
                        int bonus = random.nextInt(8) + 5;
                        gameState.addMinerals(bonus);
                        event.setMineralChange(bonus);
                        event.setMessage("💎 发现了晶洞！获得 " + bonus + " 个高品质矿物");
                    } else {
                        cumulative += eventConfig.getFossilProb();
                        if (roll < cumulative) {
                            event.setType(DigEvent.DigEventType.FOSSIL_CLUSTER);
                            event.setName("化石群");
                            event.setFragmentBonus(2);
                            event.setMessage("🦴 发现了化石群！下次获得碎片时额外+2");
                            EventState fossilState = EventState.createFossilClusterEvent(2);
                            eventStateRepository.save(fossilState);
                        } else {
                            event.setType(DigEvent.DigEventType.TIME_RIFT);
                            event.setName("时空裂隙");
                            int bonus = random.nextInt(20) + 15;
                            gameState.addMinerals(bonus);
                            event.setMineralChange(bonus);
                            event.setMessage("🌀 时空裂隙！大量神秘能量涌现，获得 " + bonus + " 个矿物！");
                        }
                    }
                }
            }
        }

        gameStateRepository.save(gameState);

        DigResult result = new DigResult(DigResult.DigResultType.EVENT, event.getMessage());
        result.setEvent(event);
        result.setStratumCode(stratum.getCode());
        result.setStratumName(stratum.getName());
        result.setDepthCode(depth.getCode());
        result.setDepthName(depth.getName());
        
        if (event.getMineralChange() != null && event.getMineralChange() > 0) {
            result.setMinerals(event.getMineralChange());
        }
        
        return result;
    }

    private ArtifactDefinition getRandomRareArtifact() {
        List<ArtifactDefinition> rareArtifacts = new ArrayList<>();
        rareArtifacts.addAll(artifactDefinitionRepository.findByRarity(ArtifactDefinition.Rarity.RARE));
        rareArtifacts.addAll(artifactDefinitionRepository.findByRarity(ArtifactDefinition.Rarity.EPIC));
        rareArtifacts.addAll(artifactDefinitionRepository.findByRarity(ArtifactDefinition.Rarity.LEGENDARY));
        
        if (rareArtifacts.isEmpty()) {
            return null;
        }
        return rareArtifacts.get(random.nextInt(rareArtifacts.size()));
    }

    private boolean isArtifactCollected(ArtifactDefinition artifact) {
        return collectedArtifactRepository.findByArtifactDefinition_Id(artifact.getId()).isPresent();
    }

    private DigResult generateMineralResult(GameState gameState, Stratum stratum, DigDepth depth,
                                              Map<String, Double> toolMultipliers) {
        int efficiencyLevel = gameState.getEfficiencyLevel();
        double efficiencyBonus = 1.0 + (efficiencyLevel - 1) * 0.1;

        int baseMin = stratum.getMineralMin();
        int baseMax = stratum.getMineralMax();
        int baseAmount = random.nextInt(baseMax - baseMin + 1) + baseMin;
        
        double toolBonus = toolMultipliers.getOrDefault("mineral", 1.0);
        int totalMinerals = (int) Math.round(baseAmount * depth.getRewardMultiplier() * efficiencyBonus * toolBonus);

        gameState.addMinerals(totalMinerals);
        gameStateRepository.save(gameState);

        DigResult result = new DigResult(DigResult.DigResultType.MINERAL, totalMinerals);
        result.setMessage("挖到了 " + totalMinerals + " 个矿物！");
        result.setStratumCode(stratum.getCode());
        result.setStratumName(stratum.getName());
        result.setDepthCode(depth.getCode());
        result.setDepthName(depth.getName());
        return result;
    }

    private DigResult generateFragmentResult(GameState gameState, Stratum stratum, DigDepth depth,
                                               Map<String, Double> toolMultipliers) {
        ArtifactDefinition.Rarity rarity = selectRarity(gameState, stratum, depth, toolMultipliers);
        List<ArtifactDefinition> artifacts = artifactDefinitionRepository.findByRarity(rarity);

        if (artifacts.isEmpty()) {
            return generateMineralResult(gameState, stratum, depth, toolMultipliers);
        }

        ArtifactDefinition selectedArtifact = artifacts.get(random.nextInt(artifacts.size()));
        int fragmentBonus = 0;
        EventState activeFossilEvent = null;

        List<EventState> activeEvents = eventStateRepository.findByIsActiveTrueAndUsesRemainingGreaterThan(0);
        for (EventState state : activeEvents) {
            if (state.getEventType() == DigEvent.DigEventType.FOSSIL_CLUSTER && 
                state.getFragmentBonus() != null && 
                state.getFragmentBonus() > 0) {
                fragmentBonus = state.getFragmentBonus();
                activeFossilEvent = state;
                break;
            }
        }

        Optional<FragmentCollection> existingCollection = fragmentCollectionRepository.findByArtifactDefinition_Id(selectedArtifact.getId());
        FragmentCollection collection;
        int fragmentsToAdd = 1 + fragmentBonus;

        if (existingCollection.isPresent()) {
            collection = existingCollection.get();
            if (collection.getIsCompleted()) {
                int bonusMinerals = 5 + (fragmentBonus > 0 ? 3 : 0);
                gameState.addMinerals(bonusMinerals);
                gameStateRepository.save(gameState);
                
                if (activeFossilEvent != null) {
                    activeFossilEvent.setUsesRemaining(activeFossilEvent.getUsesRemaining() - 1);
                    if (activeFossilEvent.getUsesRemaining() <= 0) {
                        activeFossilEvent.setIsActive(false);
                    }
                    eventStateRepository.save(activeFossilEvent);
                }
                
                DigResult result = new DigResult(DigResult.DigResultType.MINERAL, bonusMinerals);
                if (fragmentBonus > 0) {
                    result.setMessage("获得重复碎片，因化石群加成转化为 " + bonusMinerals + " 个矿物！");
                } else {
                    result.setMessage("获得重复碎片，转化为 5 个矿物！");
                }
                result.setStratumCode(stratum.getCode());
                result.setStratumName(stratum.getName());
                result.setDepthCode(depth.getCode());
                result.setDepthName(depth.getName());
                return result;
            }
        } else {
            collection = new FragmentCollection(selectedArtifact);
        }

        for (int i = 0; i < fragmentsToAdd; i++) {
            collection.addFragment();
        }
        fragmentCollectionRepository.save(collection);

        if (activeFossilEvent != null) {
            activeFossilEvent.setUsesRemaining(activeFossilEvent.getUsesRemaining() - 1);
            if (activeFossilEvent.getUsesRemaining() <= 0) {
                activeFossilEvent.setIsActive(false);
            }
            eventStateRepository.save(activeFossilEvent);
        }

        if (collection.canSynthesize()) {
            return synthesizeArtifact(gameState, collection, selectedArtifact, stratum, depth);
        }

        String bonusText = fragmentBonus > 0 ? "（化石群加成 +" + fragmentBonus + "）" : "";
        DigResult result = new DigResult(
            DigResult.DigResultType.FRAGMENT,
            selectedArtifact,
            collection.getFragmentsCollected(),
            selectedArtifact.getFragmentsRequired()
        );
        result.setMessage("获得了「" + selectedArtifact.getName() + "」碎片！(" + 
            collection.getFragmentsCollected() + "/" + selectedArtifact.getFragmentsRequired() + ")" + bonusText);
        result.setStratumCode(stratum.getCode());
        result.setStratumName(stratum.getName());
        result.setDepthCode(depth.getCode());
        result.setDepthName(depth.getName());
        return result;
    }

    private ArtifactDefinition.Rarity selectRarity(GameState gameState, Stratum stratum, DigDepth depth,
                                                     Map<String, Double> toolMultipliers) {
        double[] rarityWeights = getRarityWeights(gameState, stratum, depth, toolMultipliers);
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

    private double[] getRarityWeights(GameState gameState, Stratum stratum, DigDepth depth,
                                        Map<String, Double> toolMultipliers) {
        int rarityLevel = gameState.getRarityLevel();
        double upgradeBonus = (rarityLevel - 1) * 0.015;
        double stratumBonus = stratum.getRarityBonus();
        double depthBonus = (depth.getRarityMultiplier() - 1.0);
        double fragmentToolBonus = (toolMultipliers.getOrDefault("fragment", 1.0) - 1.0) * 0.1;
        double totalBonus = upgradeBonus + stratumBonus + depthBonus + fragmentToolBonus;

        double common = 0.45 - totalBonus;
        double uncommon = 0.30;
        double rare = 0.15 + totalBonus * 0.5;
        double epic = 0.08 + totalBonus * 0.3;
        double legendary = 0.02 + totalBonus * 0.2;

        common = Math.max(0.15, common);
        rare = Math.min(0.40, rare);
        epic = Math.min(0.25, epic);
        legendary = Math.min(0.20, legendary);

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
                                         ArtifactDefinition artifact, Stratum stratum, DigDepth depth) {
        collection.setIsCompleted(true);
        fragmentCollectionRepository.save(collection);

        CollectedArtifact collectedArtifact = new CollectedArtifact(artifact);
        collectedArtifactRepository.save(collectedArtifact);

        gameState.incrementArtifactsCollected();
        gameStateRepository.save(gameState);
        
        civilizationClueService.checkAndUnlockClues(gameState.getId());

        DigResult result = new DigResult(DigResult.DigResultType.SYNTHESIZED, artifact, 
            artifact.getFragmentsRequired(), artifact.getFragmentsRequired());
        result.setArtifactSynthesized(true);
        result.setSynthesizedArtifact(artifact);
        result.setMessage("🎉 恭喜！集齐碎片合成了「" + artifact.getName() + "」！");
        result.setStratumCode(stratum.getCode());
        result.setStratumName(stratum.getName());
        result.setDepthCode(depth.getCode());
        result.setDepthName(depth.getName());
        return result;
    }

    private DigResult generateEmptyResult(Stratum stratum, DigDepth depth) {
        DigResult result = new DigResult(DigResult.DigResultType.EMPTY, "什么都没有挖到...");
        result.setStratumCode(stratum.getCode());
        result.setStratumName(stratum.getName());
        result.setDepthCode(depth.getCode());
        result.setDepthName(depth.getName());
        return result;
    }

    @Transactional
    public Map<String, Object> upgrade(String upgradeType) {
        GameState gameState = getOrCreateGameState();
        
        UpgradeBranch.UpgradeType type;
        try {
            type = UpgradeBranch.UpgradeType.valueOf(upgradeType.toUpperCase());
        } catch (IllegalArgumentException e) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "无效的升级类型");
            return result;
        }

        int currentLevel;
        int cost;
        String name;

        switch (type) {
            case EFFICIENCY:
                currentLevel = gameState.getEfficiencyLevel();
                name = "挖掘效率";
                break;
            case RARITY:
                currentLevel = gameState.getRarityLevel();
                name = "稀有率";
                break;
            case STABILITY:
                currentLevel = gameState.getStabilityLevel();
                name = "稳定性";
                break;
            default:
                currentLevel = 1;
                name = "未知";
        }

        cost = getBranchUpgradeCost(currentLevel);
        Map<String, Object> result = new HashMap<>();
        result.put("success", false);

        if (currentLevel >= MAX_UPGRADE_LEVEL) {
            result.put("message", name + "已达最高等级");
            result.put("currentLevel", currentLevel);
            return result;
        }

        if (gameState.getMineralCount() < cost) {
            result.put("message", "矿物不足，需要 " + cost + " 个矿物");
            result.put("cost", cost);
            result.put("currentLevel", currentLevel);
            return result;
        }

        gameState.subtractMinerals(cost);
        
        switch (type) {
            case EFFICIENCY:
                gameState.incrementEfficiencyLevel();
                break;
            case RARITY:
                gameState.incrementRarityLevel();
                break;
            case STABILITY:
                gameState.incrementStabilityLevel();
                break;
        }
        
        gameStateRepository.save(gameState);

        int newLevel = currentLevel + 1;
        result.put("success", true);
        result.put("message", name + "升级成功！当前等级: " + newLevel);
        result.put("type", type.name());
        result.put("newLevel", newLevel);
        result.put("nextCost", getBranchUpgradeCost(newLevel));
        result.put("remainingMinerals", gameState.getMineralCount());
        return result;
    }

    public int getBranchUpgradeCost(int currentLevel) {
        if (currentLevel >= MAX_UPGRADE_LEVEL) {
            return 0;
        }
        return (int) (15 * Math.pow(1.6, currentLevel - 1));
    }

    public List<UpgradeBranch> getUpgradeBranches(GameState gameState) {
        List<UpgradeBranch> branches = new ArrayList<>();

        UpgradeBranch efficiency = new UpgradeBranch();
        efficiency.setType(UpgradeBranch.UpgradeType.EFFICIENCY);
        efficiency.setName("挖掘效率");
        efficiency.setDescription("提升矿物获取数量");
        efficiency.setCurrentLevel(gameState.getEfficiencyLevel());
        efficiency.setMaxLevel(MAX_UPGRADE_LEVEL);
        efficiency.setUpgradeCost(getBranchUpgradeCost(gameState.getEfficiencyLevel()));
        efficiency.setIcon("⚡");
        branches.add(efficiency);

        UpgradeBranch rarity = new UpgradeBranch();
        rarity.setType(UpgradeBranch.UpgradeType.RARITY);
        rarity.setName("稀有率");
        rarity.setDescription("提升稀有遗物碎片出现概率");
        rarity.setCurrentLevel(gameState.getRarityLevel());
        rarity.setMaxLevel(MAX_UPGRADE_LEVEL);
        rarity.setUpgradeCost(getBranchUpgradeCost(gameState.getRarityLevel()));
        rarity.setIcon("⭐");
        branches.add(rarity);

        UpgradeBranch stability = new UpgradeBranch();
        stability.setType(UpgradeBranch.UpgradeType.STABILITY);
        stability.setName("稳定性");
        stability.setDescription("降低负面事件概率，减少空挖几率");
        stability.setCurrentLevel(gameState.getStabilityLevel());
        stability.setMaxLevel(MAX_UPGRADE_LEVEL);
        stability.setUpgradeCost(getBranchUpgradeCost(gameState.getStabilityLevel()));
        stability.setIcon("🛡️");
        branches.add(stability);

        return branches;
    }

    @Transactional
    public Map<String, Object> unlockStratum(String stratumCode) {
        GameState gameState = getOrCreateGameState();
        Optional<Stratum> stratumOpt = stratumRepository.findByCode(stratumCode);
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", false);

        if (stratumOpt.isEmpty()) {
            result.put("message", "地层不存在");
            return result;
        }

        Stratum stratum = stratumOpt.get();
        
        if (!stratum.getIsLocked()) {
            result.put("message", "该地层已解锁");
            result.put("stratum", stratum);
            return result;
        }

        if (gameState.getMineralCount() < stratum.getUnlockCost()) {
            result.put("message", "矿物不足，需要 " + stratum.getUnlockCost() + " 个矿物");
            result.put("required", stratum.getUnlockCost());
            result.put("current", gameState.getMineralCount());
            return result;
        }

        gameState.subtractMinerals(stratum.getUnlockCost());
        gameStateRepository.save(gameState);

        stratum.setIsLocked(false);
        stratumRepository.save(stratum);

        result.put("success", true);
        result.put("message", "成功解锁「" + stratum.getName() + "」！");
        result.put("stratum", stratum);
        result.put("remainingMinerals", gameState.getMineralCount());
        return result;
    }

    @Transactional
    public Map<String, Object> selectStratum(String stratumCode) {
        GameState gameState = getOrCreateGameState();
        Optional<Stratum> stratumOpt = stratumRepository.findByCode(stratumCode);
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", false);

        if (stratumOpt.isEmpty()) {
            result.put("message", "地层不存在");
            return result;
        }

        Stratum stratum = stratumOpt.get();
        
        if (stratum.getIsLocked()) {
            result.put("message", "该地层尚未解锁");
            return result;
        }

        gameState.setCurrentStratum(stratumCode);
        gameStateRepository.save(gameState);

        result.put("success", true);
        result.put("message", "已切换至「" + stratum.getName() + "」");
        result.put("stratum", stratum);
        return result;
    }

    public List<Stratum> getAllStrata() {
        return stratumRepository.findAllByOrderByDepthLevelAsc();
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
        eventStateRepository.deleteAll();
        gameStateRepository.deleteAll();
        stratumRepository.deleteAll();
    }
}
