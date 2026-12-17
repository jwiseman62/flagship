package com.flagship.project;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProjectRepository extends JpaRepository<Project, UUID> {
    List<Project> findByOrganizationIdOrderByCreatedAtAsc(UUID organizationId);
    boolean existsByOrganizationIdAndKey(UUID organizationId, String key);

    @Query("select p.organization.id from Project p where p.id = :projectId")
    Optional<UUID> findOrganizationIdById(@Param("projectId") UUID projectId);
}