package com.artifactminer.repository;

import com.artifactminer.model.CombinationRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CombinationRuleRepository extends JpaRepository<CombinationRule, Long> {
    
    List<CombinationRule> findByIsActiveTrueOrderBySortOrderAsc();
    
    List<CombinationRule> findByIsActiveTrueAndIsHiddenFalseOrderBySortOrderAsc();
    
    Optional<CombinationRule> findByRuleCode(String ruleCode);
    
    @Query("SELECT cr FROM CombinationRule cr WHERE cr.isActive = true " +
           "AND ((cr.inputArtifact1.id = :artifactId1 AND cr.inputArtifact2.id = :artifactId2) " +
           "OR (cr.inputArtifact1.id = :artifactId2 AND cr.inputArtifact2.id = :artifactId1))")
    List<CombinationRule> findByTwoInputs(@Param("artifactId1") Long artifactId1, @Param("artifactId2") Long artifactId2);
    
    @Query("SELECT cr FROM CombinationRule cr WHERE cr.isActive = true " +
           "AND cr.inputArtifact1.id = :artifactId1 " +
           "AND cr.inputArtifact2.id = :artifactId2 " +
           "AND cr.inputArtifact3.id = :artifactId3")
    List<CombinationRule> findByThreeInputs(@Param("artifactId1") Long artifactId1, 
                                              @Param("artifactId2") Long artifactId2,
                                              @Param("artifactId3") Long artifactId3);
    
    @Query("SELECT cr FROM CombinationRule cr WHERE cr.isActive = true " +
           "AND (cr.inputArtifact1.id = :artifactId " +
           "OR cr.inputArtifact2.id = :artifactId " +
           "OR cr.inputArtifact3.id = :artifactId)")
    List<CombinationRule> findByAnyInputArtifact(@Param("artifactId") Long artifactId);
    
    @Query("SELECT cr FROM CombinationRule cr WHERE cr.isActive = true " +
           "AND cr.outputArtifact.id = :artifactId")
    List<CombinationRule> findByOutputArtifact(@Param("artifactId") Long artifactId);
}
