package com.flagship.flag;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface FlagConfigRepository extends JpaRepository<FlagConfig, UUID> {

    @EntityGraph(attributePaths = "environment")
    List<FlagConfig> findByFlagId(UUID flagId);

    Optional<FlagConfig> findByFlagIdAndEnvironmentId(UUID flagId, UUID environmentId);

    /** One query for the whole SDK snapshot, no N+1. */
    @Query("""
            select new com.flagship.flag.FlagState(f.key, c.enabled)
            from FlagConfig c join c.flag f
            where c.environment.id = :environmentId and f.archived = false
            order by f.key""")
    List<FlagState> findStatesForEnvironment(@Param("environmentId") UUID environmentId);
}