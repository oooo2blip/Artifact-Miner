package com.artifactminer.repository;

import com.artifactminer.model.FragmentCollection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FragmentCollectionRepository extends JpaRepository<FragmentCollection, Long> {
    Optional<FragmentCollection> findByArtifactDefinition_Id(Long artifactDefinitionId);
    List<FragmentCollection> findByIsCompletedFalse();
    List<FragmentCollection> findByIsCompletedTrue();
}
