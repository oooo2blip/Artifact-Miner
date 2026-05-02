package com.artifactminer.service;

import com.artifactminer.model.ArtifactDefinition;
import com.artifactminer.model.CombinationRule;
import com.artifactminer.repository.ArtifactDefinitionRepository;
import com.artifactminer.repository.CombinationRuleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class ArtifactInitializer implements CommandLineRunner {

    @Autowired
    private ArtifactDefinitionRepository artifactDefinitionRepository;

    @Autowired
    private CombinationRuleRepository combinationRuleRepository;

    @Override
    @Transactional
    public void run(String... args) {
        if (artifactDefinitionRepository.count() > 0) {
            initializeCombinationRules();
            return;
        }

        List<ArtifactDefinition> artifacts = Arrays.asList(
            new ArtifactDefinition("古老铜币", "古代文明的通用货币，虽然锈蚀但依然闪烁着历史的光芒。", 3, ArtifactDefinition.Rarity.COMMON),
            new ArtifactDefinition("陶器碎片", "精美的彩陶碎片，描绘着远古的生活场景。", 3, ArtifactDefinition.Rarity.COMMON),
            new ArtifactDefinition("石器工具", "打磨精细的史前石器，见证了人类智慧的萌芽。", 4, ArtifactDefinition.Rarity.COMMON),
            new ArtifactDefinition("青铜箭头", "锋利的青铜箭头，可能曾属于一位勇敢的战士。", 4, ArtifactDefinition.Rarity.UNCOMMON),
            new ArtifactDefinition("玉石印章", "精美的玉石印章，雕刻着神秘的古老文字。", 4, ArtifactDefinition.Rarity.UNCOMMON),
            new ArtifactDefinition("骨笛残片", "用鸟骨制成的古老乐器，或许能奏响来自远古的旋律。", 5, ArtifactDefinition.Rarity.UNCOMMON),
            new ArtifactDefinition("金箔碎片", "闪烁着金光的金箔，曾是王室奢华的象征。", 4, ArtifactDefinition.Rarity.RARE),
            new ArtifactDefinition("琥珀古虫", "封印在晶莹琥珀中的远古昆虫，保存了千万年的生命。", 5, ArtifactDefinition.Rarity.RARE),
            new ArtifactDefinition("青铜礼器碎片", "古代祭祀用的青铜礼器碎片，承载着神圣的仪式记忆。", 5, ArtifactDefinition.Rarity.RARE),
            new ArtifactDefinition("玉璧残片", "祭祀天地的玉璧残片，蕴含着古人对宇宙的敬畏。", 5, ArtifactDefinition.Rarity.EPIC),
            new ArtifactDefinition("甲骨文片", "刻有古老文字的龟甲碎片，记载着商代的占卜与历史。", 5, ArtifactDefinition.Rarity.EPIC),
            new ArtifactDefinition("金缕玉衣残片", "古代帝王的葬服残片，金线连接着玉片，彰显着无上的尊贵。", 5, ArtifactDefinition.Rarity.LEGENDARY),
            new ArtifactDefinition("传说神器碎片", "传说中的神器碎片，散发出神秘的能量，据说集齐后能唤醒沉睡的力量。", 5, ArtifactDefinition.Rarity.LEGENDARY)
        );

        artifactDefinitionRepository.saveAll(artifacts);
        initializeCombinationRules();
    }

    @Transactional
    public void initializeCombinationRules() {
        if (combinationRuleRepository.count() > 0) {
            return;
        }

        List<ArtifactDefinition> allArtifacts = artifactDefinitionRepository.findAll();
        Map<String, ArtifactDefinition> artifactMap = new HashMap<>();
        for (ArtifactDefinition a : allArtifacts) {
            artifactMap.put(a.getName(), a);
        }

        ArtifactDefinition ancientCoin = artifactMap.get("古老铜币");
        ArtifactDefinition potteryShard = artifactMap.get("陶器碎片");
        ArtifactDefinition stoneTool = artifactMap.get("石器工具");
        ArtifactDefinition bronzeArrowhead = artifactMap.get("青铜箭头");
        ArtifactDefinition jadeSeal = artifactMap.get("玉石印章");
        ArtifactDefinition boneFlute = artifactMap.get("骨笛残片");
        ArtifactDefinition goldFoil = artifactMap.get("金箔碎片");
        ArtifactDefinition amberInsect = artifactMap.get("琥珀古虫");
        ArtifactDefinition bronzeRitual = artifactMap.get("青铜礼器碎片");
        ArtifactDefinition jadeBi = artifactMap.get("玉璧残片");
        ArtifactDefinition oracleBone = artifactMap.get("甲骨文片");
        ArtifactDefinition jadeSuit = artifactMap.get("金缕玉衣残片");
        ArtifactDefinition legendaryArtifact = artifactMap.get("传说神器碎片");

        if (ancientCoin != null && bronzeArrowhead != null) {
            CombinationRule rule1 = createCombinationRule(
                "COMBO_COMMON_TO_RARE_1",
                "古老铜器合成",
                "将古老铜币与陶器碎片融合，可获得青铜箭头。",
                ancientCoin, potteryShard, bronzeArrowhead,
                1
            );
            combinationRuleRepository.save(rule1);
        }

        if (potteryShard != null && jadeSeal != null) {
            CombinationRule rule2 = createCombinationRule(
                "COMBO_COMMON_TO_RARE_2",
                "陶器艺术合成",
                "陶器碎片与石器工具的组合，可获得玉石印章。",
                potteryShard, stoneTool, jadeSeal,
                2
            );
            combinationRuleRepository.save(rule2);
        }

        if (stoneTool != null && boneFlute != null) {
            CombinationRule rule3 = createCombinationRule(
                "COMBO_COMMON_TO_RARE_3",
                "远古工艺合成",
                "石器工具与古老铜币的组合，可获得骨笛残片。",
                stoneTool, ancientCoin, boneFlute,
                3
            );
            combinationRuleRepository.save(rule3);
        }

        if (bronzeArrowhead != null && goldFoil != null) {
            CombinationRule rule4 = createCombinationRule(
                "COMBO_RARE_TO_EPIC_1",
                "青铜黄金合成",
                "青铜箭头与玉石印章的组合，可获得珍贵的金箔碎片。",
                bronzeArrowhead, jadeSeal, goldFoil,
                10
            );
            combinationRuleRepository.save(rule4);
        }

        if (jadeSeal != null && amberInsect != null) {
            CombinationRule rule5 = createCombinationRule(
                "COMBO_RARE_TO_EPIC_2",
                "玉石琥珀合成",
                "玉石印章与骨笛残片的组合，可获得神秘的琥珀古虫。",
                jadeSeal, boneFlute, amberInsect,
                11
            );
            combinationRuleRepository.save(rule5);
        }

        if (boneFlute != null && bronzeRitual != null) {
            CombinationRule rule6 = createCombinationRule(
                "COMBO_RARE_TO_EPIC_3",
                "音乐礼器合成",
                "骨笛残片与青铜箭头的组合，可获得青铜礼器碎片。",
                boneFlute, bronzeArrowhead, bronzeRitual,
                12
            );
            combinationRuleRepository.save(rule6);
        }

        if (goldFoil != null && jadeBi != null) {
            CombinationRule rule7 = createCombinationRule(
                "COMBO_EPIC_TO_LEGENDARY_1",
                "金玉合一",
                "金箔碎片与琥珀古虫的组合，可获得史诗级的玉璧残片。",
                goldFoil, amberInsect, jadeBi,
                20
            );
            combinationRuleRepository.save(rule7);
        }

        if (amberInsect != null && oracleBone != null) {
            CombinationRule rule8 = createCombinationRule(
                "COMBO_EPIC_TO_LEGENDARY_2",
                "远古记忆合成",
                "琥珀古虫与青铜礼器碎片的组合，可获得神秘的甲骨文片。",
                amberInsect, bronzeRitual, oracleBone,
                21
            );
            combinationRuleRepository.save(rule8);
        }

        if (jadeBi != null && jadeSuit != null) {
            CombinationRule rule9 = createCombinationRule(
                "COMBO_LEGENDARY_COMBO_1",
                "帝王之玉",
                "玉璧残片与甲骨文片的神圣组合，可获得传说中的金缕玉衣残片。",
                jadeBi, oracleBone, jadeSuit,
                30
            );
            combinationRuleRepository.save(rule9);
        }

        if (oracleBone != null && legendaryArtifact != null) {
            CombinationRule rule10 = createCombinationRule(
                "COMBO_LEGENDARY_COMBO_2",
                "神器觉醒",
                "甲骨文片与金缕玉衣残片的终极组合，可唤醒传说神器碎片。",
                oracleBone, jadeSuit, legendaryArtifact,
                31
            );
            rule10.setIsHidden(true);
            rule10.setDiscoveryRequirement("需要先解锁金缕玉衣残片才能发现此配方");
            combinationRuleRepository.save(rule10);
        }
    }

    private CombinationRule createCombinationRule(
        String ruleCode,
        String ruleName,
        String description,
        ArtifactDefinition input1,
        ArtifactDefinition input2,
        ArtifactDefinition output,
        int sortOrder
    ) {
        CombinationRule rule = new CombinationRule();
        rule.setRuleCode(ruleCode);
        rule.setRuleName(ruleName);
        rule.setDescription(description);
        rule.setInputArtifact1(input1);
        rule.setInputCount1(1);
        rule.setInputArtifact2(input2);
        rule.setInputCount2(1);
        rule.setOutputArtifact(output);
        rule.setIsHidden(false);
        rule.setIsActive(true);
        rule.setSortOrder(sortOrder);
        return rule;
    }
}
