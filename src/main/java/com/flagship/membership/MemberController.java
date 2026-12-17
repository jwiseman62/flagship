package com.flagship.membership;

import com.flagship.membership.MemberDtos.AddMemberRequest;
import com.flagship.membership.MemberDtos.MemberResponse;
import com.flagship.membership.MemberDtos.UpdateRoleRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/orgs/{orgId}/members")
public class MemberController {

    private final MemberService service;
    private final AccessService access;

    public MemberController(MemberService service, AccessService access) {
        this.service = service;
        this.access = access;
    }

    @GetMapping
    public List<MemberResponse> list(@PathVariable UUID orgId) {
        access.requireOrgRole(orgId, Role.VIEWER);
        return service.list(orgId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MemberResponse add(@PathVariable UUID orgId, @Valid @RequestBody AddMemberRequest request) {
        Role actorRole = access.requireOrgRole(orgId, Role.ADMIN);
        return service.add(orgId, actorRole, request);
    }

    @PatchMapping("/{userId}")
    public MemberResponse changeRole(@PathVariable UUID orgId, @PathVariable UUID userId,
                                     @Valid @RequestBody UpdateRoleRequest request) {
        access.requireOrgRole(orgId, Role.OWNER);
        return service.changeRole(orgId, userId, request.role());
    }

    @DeleteMapping("/{userId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(@PathVariable UUID orgId, @PathVariable UUID userId) {
        Role actorRole = access.requireOrgRole(orgId, Role.ADMIN);
        service.remove(orgId, actorRole, userId);
    }
}