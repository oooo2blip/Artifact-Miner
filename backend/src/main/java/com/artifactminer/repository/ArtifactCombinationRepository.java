package com.artifactminer.repository;

import com.artifactminer.model.ArtifactCombination;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ArtifactCombinationRepository extends JpaRepository<ArtifactCombination, Long> {
    
    List<ArtifactCombination> findByGameStateIdOrderByCombinedAtDesc(Long gameStateId);
    
    List<ArtifactCombination> findByCombinationRuleId(Long ruleId);
    
    Optional<ArtifactCombination> findByGameStateIdAndCombinationRuleId(Long gameStateId, Long ruleId);
    
    boolean existsByGameStateIdAndCombinationRuleId(Long gameStateId, Long ruleId);
    
    long countByGameStateId(Long gameStateId);
}
