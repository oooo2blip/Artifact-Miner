package com.artifactminer.service;

import com.artifactminer.model.ArtifactDefinition;
import com.artifactminer.repository.ArtifactDefinitionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

@Component
public class ArtifactInitializer implements CommandLineRunner {

    @Autowired
    private ArtifactDefinitionRepository artifactDefinitionRepository;

    @Override
    @Transactional
    public void run(String... args) {
        if (artifactDefinitionRepository.count() > 0) {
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
    }
}
