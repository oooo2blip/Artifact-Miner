package com.artifactminer.repository;

import com.artifactminer.model.UndergroundStructure;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UndergroundStructureRepository extends JpaRepository<UndergroundStructure, Long> {
    
    Optional<UndergroundStructure> findByGameStateId(Long gameStateId);
    
    Optional<UndergroundStructure> findBySeed(Long seed);
    
    boolean existsByGameStateId(Long gameStateId);
}
