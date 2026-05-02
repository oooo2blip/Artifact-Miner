package com.artifactminer.repository;

import com.artifactminer.model.Tool;
import com.artifactminer.model.ToolType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ToolRepository extends JpaRepository<Tool, Long> {
    
    List<Tool> findByGameStateId(Long gameStateId);
    
    Optional<Tool> findByGameStateIdAndToolType(Long gameStateId, ToolType toolType);
    
    Optional<Tool> findByGameStateIdAndIsEquippedTrue(Long gameStateId);
    
    List<Tool> findByGameStateIdAndIsUnlockedTrue(Long gameStateId);
    
    boolean existsByGameStateIdAndToolType(Long gameStateId, ToolType toolType);
}
