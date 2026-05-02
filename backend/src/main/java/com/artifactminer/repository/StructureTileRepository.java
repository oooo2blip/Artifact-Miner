package com.artifactminer.repository;

import com.artifactminer.model.StructureTile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StructureTileRepository extends JpaRepository<StructureTile, Long> {
    
    List<StructureTile> findByStructureId(Long structureId);
    
    Optional<StructureTile> findByStructureIdAndXAndY(Long structureId, int x, int y);
    
    List<StructureTile> findByStructureIdAndIsExploredTrue(Long structureId);
    
    List<StructureTile> findByStructureIdAndIsMinedTrue(Long structureId);
    
    @Query("SELECT COUNT(st) FROM StructureTile st WHERE st.structure.id = :structureId")
    long countByStructureId(@Param("structureId") Long structureId);
    
    @Query("SELECT COUNT(st) FROM StructureTile st WHERE st.structure.id = :structureId AND st.isExplored = true")
    long countExploredByStructureId(@Param("structureId") Long structureId);
    
    @Query("SELECT COUNT(st) FROM StructureTile st WHERE st.structure.id = :structureId AND st.isMined = true")
    long countMinedByStructureId(@Param("structureId") Long structureId);
}
