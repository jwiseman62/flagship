package com.flagship.organization;

import com.flagship.membership.Role;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.OffsetDateTime;
import java.util.UUID;

public final class OrganizationDtos {

    private OrganizationDtos() {}

    public record CreateOrganizationRequest(
            @NotBlank @Size(max = 100) String name,
            @NotBlank @Size(max = 60)
            @Pattern(regexp = "^[a-z0-9]+(-[a-z0-9]+)*$",
                     message = "must be lowercase letters, numbers and hyphens")
            String slug
    ) {}

    /** An organization as seen by one of its members, with their role. */
    public record MyOrganizationResponse(UUID id, String name, String slug, Role role) {}

    public record OrganizationResponse(UUID id, String name, String slug, OffsetDateTime createdAt) {
        static OrganizationResponse from(Organization org) {
            return new OrganizationResponse(org.getId(), org.getName(), org.getSlug(), org.getCreatedAt());
        }
    }
}