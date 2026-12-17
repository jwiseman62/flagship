package com.flagship.organization;

import com.flagship.common.ConflictException;
import com.flagship.common.NotFoundException;
import com.flagship.membership.Membership;
import com.flagship.membership.MembershipRepository;
import com.flagship.membership.Role;
import com.flagship.organization.OrganizationDtos.CreateOrganizationRequest;
import com.flagship.organization.OrganizationDtos.MyOrganizationResponse;
import com.flagship.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class OrganizationService {

    private final OrganizationRepository organizations;
    private final MembershipRepository memberships;
    private final UserRepository users;

    public OrganizationService(OrganizationRepository organizations,
                               MembershipRepository memberships,
                               UserRepository users) {
        this.organizations = organizations;
        this.memberships = memberships;
        this.users = users;
    }

    /** Creates the organization and makes the creator its first OWNER. */
    @Transactional
    public Organization create(CreateOrganizationRequest request, UUID creatorId) {
        if (organizations.existsBySlug(request.slug())) {
            throw new ConflictException("Organization slug '" + request.slug() + "' is already taken");
        }
        Organization org = organizations.save(new Organization(request.name(), request.slug()));
        memberships.save(new Membership(users.getReferenceById(creatorId), org, Role.OWNER));
        return org;
    }

    @Transactional(readOnly = true)
    public List<MyOrganizationResponse> listForUser(UUID userId) {
        return memberships.findByUserIdOrderByCreatedAtAsc(userId).stream()
                .map(m -> new MyOrganizationResponse(
                        m.getOrganization().getId(), m.getOrganization().getName(),
                        m.getOrganization().getSlug(), m.getRole()))
                .toList();
    }

    /** Internal lookup, no access check. Controllers check access first. */
    @Transactional(readOnly = true)
    public Organization get(UUID id) {
        return organizations.findById(id)
                .orElseThrow(() -> new NotFoundException("Organization " + id + " not found"));
    }
}