package com.artifactminer.repository;

import com.artifactminer.model.CivilizationClue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CivilizationClueRepository extends JpaRepository<CivilizationClue, Long> {
    
    List<CivilizationClue> findAllByOrderBySortOrderAsc();
    
    List<CivilizationClue> findByIsUnlockedTrueOrderBySortOrderAsc();
    
    Optional<CivilizationClue> findByClueCode(String clueCode);
    
    List<CivilizationClue> findByCivilizationEraOrderBySortOrderAsc(String civilizationEra);
    
    List<CivilizationClue> findByThemeOrderBySortOrderAsc(String theme);
}
