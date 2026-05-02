package com.artifactminer.repository;

import com.artifactminer.model.ExploredTile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ExploredTileRepository extends JpaRepository<ExploredTile, Long> {
    
    List<ExploredTile> findByGameStateId(Long gameStateId);
    
    List<ExploredTile> findByGameStateIdAndDepthLevel(Long gameStateId, Integer depthLevel);
    
    Optional<ExploredTile> findByGameStateIdAndXAndYAndDepthLevel(
        Long gameStateId, Integer x, Integer y, Integer depthLevel);
    
    List<ExploredTile> findByGameStateIdAndIsMinedTrue(Long gameStateId);
    
    @Query("SELECT COUNT(et) FROM ExploredTile et WHERE et.gameStateId = :gameStateId AND et.depthLevel = :depthLevel")
    long countByGameStateIdAndDepthLevel(@Param("gameStateId") Long gameStateId, 
                                          @Param("depthLevel") Integer depthLevel);
    
    @Query("SELECT COUNT(et) FROM ExploredTile et WHERE et.gameStateId = :gameStateId " +
           "AND et.depthLevel = :depthLevel AND et.isMined = true")
    long countMinedByGameStateIdAndDepthLevel(@Param("gameStateId") Long gameStateId,
                                                 @Param("depthLevel") Integer depthLevel);
    
    boolean existsByGameStateIdAndXAndYAndDepthLevel(Long gameStateId, Integer x, Integer y, Integer depthLevel);
}
