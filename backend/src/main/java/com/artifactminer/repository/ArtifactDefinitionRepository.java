package com.artifactminer.repository;

import com.artifactminer.model.ArtifactDefinition;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ArtifactDefinitionRepository extends JpaRepository<ArtifactDefinition, Long> {
    List<ArtifactDefinition> findByRarity(ArtifactDefinition.Rarity rarity);
}
