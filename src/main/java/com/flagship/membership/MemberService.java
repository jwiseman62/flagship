package com.flagship.membership;

import com.flagship.common.ConflictException;
import com.flagship.common.ForbiddenException;
import com.flagship.common.NotFoundException;
import com.flagship.membership.MemberDtos.AddMemberRequest;
import com.flagship.membership.MemberDtos.MemberResponse;
import com.flagship.organization.OrganizationRepository;
import com.flagship.user.AuthService;
import com.flagship.user.User;
import com.flagship.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class MemberService {

    private final MembershipRepository memberships;
    private final UserRepository users;
    private final OrganizationRepository organizations;

    public MemberService(MembershipRepository memberships, UserRepository users,
                         OrganizationRepository organizations) {
        this.memberships = memberships;
        this.users = users;
        this.organizations = organizations;
    }

    @Transactional(readOnly = true)
    public List<MemberResponse> list(UUID orgId) {
        return memberships.findByOrganizationIdOrderByCreatedAtAsc(orgId).stream()
                .map(MemberResponse::from)
                .toList();
    }

    @Transactional
    public MemberResponse add(UUID orgId, Role actorRole, AddMemberRequest request) {
        if (request.role() == Role.OWNER && actorRole != Role.OWNER) {
            throw new ForbiddenException("Only owners can add other owners");
        }
        User user = users.findByEmail(AuthService.normalize(request.email()))
                .orElseThrow(() -> new NotFoundException("No account found for " + request.email()));
        if (memberships.existsByUserIdAndOrganizationId(user.getId(), orgId)) {
            throw new ConflictException(request.email() + " is already a member");
        }
        Membership membership = memberships.save(
                new Membership(user, organizations.getReferenceById(orgId), request.role()));
        return MemberResponse.from(membership);
    }

    @Transactional
    public MemberResponse changeRole(UUID orgId, UUID userId, Role newRole) {
        Membership membership = find(orgId, userId);
        if (membership.getRole() == Role.OWNER && newRole != Role.OWNER) {
            ensureNotLastOwner(orgId);
        }
        membership.changeRole(newRole);
        return MemberResponse.from(membership);
    }

    @Transactional
    public void remove(UUID orgId, Role actorRole, UUID userId) {
        Membership membership = find(orgId, userId);
        if (membership.getRole() == Role.OWNER) {
            if (actorRole != Role.OWNER) {
                throw new ForbiddenException("Only owners can remove other owners");
            }
            ensureNotLastOwner(orgId);
        }
        memberships.delete(membership);
    }

    private Membership find(UUID orgId, UUID userId) {
        return memberships.findByUserIdAndOrganizationId(userId, orgId)
                .orElseThrow(() -> new NotFoundException("Member not found"));
    }

    /** An organization must always have at least one owner. */
    private void ensureNotLastOwner(UUID orgId) {
        if (memberships.countByOrganizationIdAndRole(orgId, Role.OWNER) <= 1) {
            throw new ConflictException("An organization must keep at least one owner");
        }
    }
}