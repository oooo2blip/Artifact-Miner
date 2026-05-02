package com.artifactminer.repository;

import com.artifactminer.model.Stratum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StratumRepository extends JpaRepository<Stratum, Long> {
    
    Optional<Stratum> findByCode(String code);
    
    Optional<Stratum> findByDepthLevel(Integer depthLevel);
    
    List<Stratum> findAllByOrderByDepthLevelAsc();
}
