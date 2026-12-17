package com.flagship.apikey;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ApiKeyRepository extends JpaRepository<ApiKey, UUID> {

    @EntityGraph(attributePaths = {"environment", "environment.project"})
    Optional<ApiKey> findByKeyHashAndRevokedFalse(String keyHash);

    @EntityGraph(attributePaths = "environment")
    List<ApiKey> findByEnvironmentProjectIdOrderByCreatedAtAsc(UUID projectId);

    Optional<ApiKey> findByIdAndEnvironmentProjectId(UUID id, UUID projectId);
}