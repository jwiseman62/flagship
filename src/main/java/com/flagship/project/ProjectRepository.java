package com.flagship.project;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ProjectRepository extends JpaRepository<Project, UUID> {
    List<Project> findByOrganizationIdOrderByCreatedAtAsc(UUID organizationId);
    boolean existsByOrganizationIdAndKey(UUID organizationId, String key);
}
