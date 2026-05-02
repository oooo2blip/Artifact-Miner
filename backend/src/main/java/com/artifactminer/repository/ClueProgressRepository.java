package com.artifactminer.repository;

import com.artifactminer.model.ClueProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ClueProgressRepository extends JpaRepository<ClueProgress, Long> {
    
    List<ClueProgress> findByGameStateIdOrderByClue_SortOrderAsc(Long gameStateId);
    
    Optional<ClueProgress> findByGameStateIdAndClueId(Long gameStateId, Long clueId);
    
    List<ClueProgress> findByGameStateIdAndIsUnlockedTrueOrderByClue_SortOrderAsc(Long gameStateId);
    
    boolean existsByGameStateIdAndClueId(Long gameStateId, Long clueId);
    
    long countByGameStateId(Long gameStateId);
    
    long countByGameStateIdAndIsUnlockedTrue(Long gameStateId);
}
