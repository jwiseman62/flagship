package com.flagship.organization;

import com.flagship.membership.AccessService;
import com.flagship.membership.Role;
import com.flagship.organization.OrganizationDtos.CreateOrganizationRequest;
import com.flagship.organization.OrganizationDtos.MyOrganizationResponse;
import com.flagship.organization.OrganizationDtos.OrganizationResponse;
import com.flagship.security.CurrentUser;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/orgs")
public class OrganizationController {

    private final OrganizationService service;
    private final AccessService access;
    private final CurrentUser currentUser;

    public OrganizationController(OrganizationService service, AccessService access, CurrentUser currentUser) {
        this.service = service;
        this.access = access;
        this.currentUser = currentUser;
    }

    /** Any signed-in user can create an organization; they become its owner. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrganizationResponse create(@Valid @RequestBody CreateOrganizationRequest request) {
        return OrganizationResponse.from(service.create(request, currentUser.id()));
    }

    /** The organizations the signed-in user belongs to. */
    @GetMapping
    public List<MyOrganizationResponse> listMine() {
        return service.listForUser(currentUser.id());
    }

    @GetMapping("/{orgId}")
    public OrganizationResponse get(@PathVariable UUID orgId) {
        access.requireOrgRole(orgId, Role.VIEWER);
        return OrganizationResponse.from(service.get(orgId));
    }
}