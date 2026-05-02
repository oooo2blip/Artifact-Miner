package com.artifactminer.repository;

import com.artifactminer.model.CollectedArtifact;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CollectedArtifactRepository extends JpaRepository<CollectedArtifact, Long> {
    List<CollectedArtifact> findAllByOrderByCollectedAtDesc();
}
