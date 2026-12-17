package com.flagship.project;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EnvironmentRepository extends JpaRepository<Environment, UUID> {
    List<Environment> findByProjectIdOrderByCreatedAtAsc(UUID projectId);
    Optional<Environment> findByProjectIdAndKey(UUID projectId, String key);
}
