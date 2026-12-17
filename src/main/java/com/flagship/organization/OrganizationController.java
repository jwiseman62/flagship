package com.flagship.organization;

import com.flagship.organization.OrganizationDtos.CreateOrganizationRequest;
import com.flagship.organization.OrganizationDtos.OrganizationResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/orgs")
public class OrganizationController {

    private final OrganizationService service;

    public OrganizationController(OrganizationService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrganizationResponse create(@Valid @RequestBody CreateOrganizationRequest request) {
        return OrganizationResponse.from(service.create(request));
    }

    @GetMapping("/{orgId}")
    public OrganizationResponse get(@PathVariable UUID orgId) {
        return OrganizationResponse.from(service.get(orgId));
    }
}
