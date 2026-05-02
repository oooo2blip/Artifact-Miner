package com.artifactminer.service;

import com.artifactminer.model.ArtifactDefinition;
import com.artifactminer.model.ArtifactDefinition.Rarity;
import com.artifactminer.model.CombinationRule;
import com.artifactminer.repository.ArtifactDefinitionRepository;
import com.artifactminer.repository.CombinationRuleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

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

        List<ArtifactDefinition> commonArtifacts = allArtifacts.stream()
            .filter(a -> a.getRarity() == Rarity.COMMON)
            .collect(Collectors.toList());

        List<ArtifactDefinition> uncommonArtifacts = allArtifacts.stream()
            .filter(a -> a.getRarity() == Rarity.UNCOMMON)
            .collect(Collectors.toList());

        List<ArtifactDefinition> rareArtifacts = allArtifacts.stream()
            .filter(a -> a.getRarity() == Rarity.RARE)
            .collect(Collectors.toList());

        List<ArtifactDefinition> epicArtifacts = allArtifacts.stream()
            .filter(a -> a.getRarity() == Rarity.EPIC)
            .collect(Collectors.toList());

        int ruleCount = 0;
        int outputIndex = 0;

        for (int i = 0; i < commonArtifacts.size(); i++) {
            for (int j = i + 1; j < commonArtifacts.size(); j++) {
                ArtifactDefinition input1 = commonArtifacts.get(i);
                ArtifactDefinition input2 = commonArtifacts.get(j);

                if (uncommonArtifacts.isEmpty()) continue;

                ArtifactDefinition output = uncommonArtifacts.get(outputIndex % uncommonArtifacts.size());
                outputIndex++;

                String ruleCode = String.format("COMBO_CC_TO_U_%03d", ruleCount + 1);
                String ruleName = String.format("%s与%s融合", input1.getName(), input2.getName());
                String description = String.format("将「%s」与「%s」进行神秘融合，可获得「%s」。", 
                    input1.getName(), input2.getName(), output.getName());

                CombinationRule rule = createCombinationRule(
                    ruleCode,
                    ruleName,
                    description,
                    input1,
                    1,
                    input2,
                    1,
                    output,
                    ruleCount + 1,
                    false,
                    true
                );

                combinationRuleRepository.save(rule);
                ruleCount++;
            }
        }

        outputIndex = 0;
        int baseSortOrder = ruleCount + 100;

        for (int i = 0; i < uncommonArtifacts.size(); i++) {
            for (int j = i + 1; j < uncommonArtifacts.size(); j++) {
                ArtifactDefinition input1 = uncommonArtifacts.get(i);
                ArtifactDefinition input2 = uncommonArtifacts.get(j);

                if (rareArtifacts.isEmpty()) continue;

                ArtifactDefinition output = rareArtifacts.get(outputIndex % rareArtifacts.size());
                outputIndex++;

                String ruleCode = String.format("COMBO_UU_TO_R_%03d", ruleCount + 1);
                String ruleName = String.format("%s与%s融合", input1.getName(), input2.getName());
                String description = String.format("将「%s」与「%s」进行神秘融合，可获得珍贵的「%s」。", 
                    input1.getName(), input2.getName(), output.getName());

                CombinationRule rule = createCombinationRule(
                    ruleCode,
                    ruleName,
                    description,
                    input1,
                    1,
                    input2,
                    1,
                    output,
                    baseSortOrder + ruleCount,
                    false,
                    true
                );

                combinationRuleRepository.save(rule);
                ruleCount++;
            }
        }

        baseSortOrder = ruleCount + 200;
        outputIndex = 0;

        List<ArtifactDefinition> legendaryArtifacts = allArtifacts.stream()
            .filter(a -> a.getRarity() == Rarity.LEGENDARY)
            .collect(Collectors.toList());

        if (!rareArtifacts.isEmpty() && !epicArtifacts.isEmpty()) {
            for (int i = 0; i < rareArtifacts.size(); i++) {
                for (int j = i + 1; j < rareArtifacts.size(); j++) {
                    ArtifactDefinition input1 = rareArtifacts.get(i);
                    ArtifactDefinition input2 = rareArtifacts.get(j);

                    ArtifactDefinition output = epicArtifacts.get(outputIndex % epicArtifacts.size());
                    outputIndex++;

                    String ruleCode = String.format("COMBO_RR_TO_E_%03d", ruleCount + 1);
                    String ruleName = String.format("%s与%s融合", input1.getName(), input2.getName());
                    String description = String.format("将「%s」与「%s」进行神秘融合，可获得史诗级的「%s」。", 
                        input1.getName(), input2.getName(), output.getName());

                    CombinationRule rule = createCombinationRule(
                        ruleCode,
                        ruleName,
                        description,
                        input1,
                        1,
                        input2,
                        1,
                        output,
                        baseSortOrder + ruleCount,
                        false,
                        true
                    );

                    combinationRuleRepository.save(rule);
                    ruleCount++;
                }
            }
        }

        if (!epicArtifacts.isEmpty() && !legendaryArtifacts.isEmpty()) {
            baseSortOrder = ruleCount + 300;
            outputIndex = 0;

            for (int i = 0; i < epicArtifacts.size(); i++) {
                for (int j = i + 1; j < epicArtifacts.size(); j++) {
                    ArtifactDefinition input1 = epicArtifacts.get(i);
                    ArtifactDefinition input2 = epicArtifacts.get(j);

                    ArtifactDefinition output = legendaryArtifacts.get(outputIndex % legendaryArtifacts.size());
                    outputIndex++;

                    String ruleCode = String.format("COMBO_EE_TO_L_%03d", ruleCount + 1);
                    String ruleName = String.format("%s与%s融合", input1.getName(), input2.getName());
                    String description = String.format("将「%s」与「%s」进行神圣融合，可获得传说级的「%s」。", 
                        input1.getName(), input2.getName(), output.getName());

                    CombinationRule rule = createCombinationRule(
                        ruleCode,
                        ruleName,
                        description,
                        input1,
                        1,
                        input2,
                        1,
                        output,
                        baseSortOrder + ruleCount,
                        false,
                        true
                    );

                    combinationRuleRepository.save(rule);
                    ruleCount++;
                }
            }
        }
    }

    private CombinationRule createCombinationRule(
        String ruleCode,
        String ruleName,
        String description,
        ArtifactDefinition input1,
        int inputCount1,
        ArtifactDefinition input2,
        int inputCount2,
        ArtifactDefinition output,
        int sortOrder,
        boolean isHidden,
        boolean isActive
    ) {
        CombinationRule rule = new CombinationRule();
        rule.setRuleCode(ruleCode);
        rule.setRuleName(ruleName);
        rule.setDescription(description);
        rule.setInputArtifact1(input1);
        rule.setInputCount1(inputCount1);
        rule.setInputArtifact2(input2);
        rule.setInputCount2(inputCount2);
        rule.setOutputArtifact(output);
        rule.setIsHidden(isHidden);
        rule.setIsActive(isActive);
        rule.setSortOrder(sortOrder);
        return rule;
    }
}
