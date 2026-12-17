package com.flagship.organization;

import com.flagship.common.ConflictException;
import com.flagship.common.NotFoundException;
import com.flagship.organization.OrganizationDtos.CreateOrganizationRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class OrganizationService {

    private final OrganizationRepository organizations;

    public OrganizationService(OrganizationRepository organizations) {
        this.organizations = organizations;
    }

    @Transactional
    public Organization create(CreateOrganizationRequest request) {
        if (organizations.existsBySlug(request.slug())) {
            throw new ConflictException("Organization slug '" + request.slug() + "' is already taken");
        }
        return organizations.save(new Organization(request.name(), request.slug()));
    }

    @Transactional(readOnly = true)
    public Organization get(UUID id) {
        return organizations.findById(id)
                .orElseThrow(() -> new NotFoundException("Organization " + id + " not found"));
    }
}
