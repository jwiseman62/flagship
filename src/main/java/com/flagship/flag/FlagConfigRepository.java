package com.flagship.flag;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface FlagConfigRepository extends JpaRepository<FlagConfig, UUID> {

    @EntityGraph(attributePaths = "environment")
    List<FlagConfig> findByFlagId(UUID flagId);

    Optional<FlagConfig> findByFlagIdAndEnvironmentId(UUID flagId, UUID environmentId);
}
