package com.flagship.membership;

import com.flagship.common.ForbiddenException;
import com.flagship.common.NotFoundException;
import com.flagship.project.ProjectRepository;
import com.flagship.security.CurrentUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Role-based access checks. Controllers call these before doing any work.
 *
 * Not a member  -> 404 (we don't reveal that the org or project exists)
 * Role too low  -> 403
 */
@Service
public class AccessService {

    private final MembershipRepository memberships;
    private final ProjectRepository projects;
    private final CurrentUser currentUser;

    public AccessService(MembershipRepository memberships, ProjectRepository projects, CurrentUser currentUser) {
        this.memberships = memberships;
        this.projects = projects;
        this.currentUser = currentUser;
    }

    /** Checks the caller's role in an organization and returns it. */
    @Transactional(readOnly = true)
    public Role requireOrgRole(UUID orgId, Role required) {
        Membership membership = memberships.findByUserIdAndOrganizationId(currentUser.id(), orgId)
                .orElseThrow(() -> new NotFoundException("Organization " + orgId + " not found"));
        return check(membership.getRole(), required);
    }

    /** Checks the caller's role in the organization that owns a project, and returns it. */
    @Transactional(readOnly = true)
    public Role requireProjectRole(UUID projectId, Role required) {
        Membership membership = projects.findOrganizationIdById(projectId)
                .flatMap(orgId -> memberships.findByUserIdAndOrganizationId(currentUser.id(), orgId))
                .orElseThrow(() -> new NotFoundException("Project " + projectId + " not found"));
        return check(membership.getRole(), required);
    }

    private static Role check(Role actual, Role required) {
        if (!actual.atLeast(required)) {
            throw new ForbiddenException("This action requires the " + required + " role or higher");
        }
        return actual;
    }
}