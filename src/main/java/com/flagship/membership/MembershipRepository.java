package com.flagship.membership;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MembershipRepository extends JpaRepository<Membership, UUID> {

    @EntityGraph(attributePaths = "user")
    Optional<Membership> findByUserIdAndOrganizationId(UUID userId, UUID organizationId);

    boolean existsByUserIdAndOrganizationId(UUID userId, UUID organizationId);

    @EntityGraph(attributePaths = "user")
    List<Membership> findByOrganizationIdOrderByCreatedAtAsc(UUID organizationId);

    @EntityGraph(attributePaths = "organization")
    List<Membership> findByUserIdOrderByCreatedAtAsc(UUID userId);

    long countByOrganizationIdAndRole(UUID organizationId, Role role);
}