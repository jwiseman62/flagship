package com.flagship.project;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public final class ProjectDtos {

    private ProjectDtos() {}

    public record CreateProjectRequest(
            @NotBlank @Size(max = 100) String name,
            @NotBlank @Size(max = 60)
            @Pattern(regexp = "^[a-z0-9]+(-[a-z0-9]+)*$",
                     message = "must be lowercase letters, numbers and hyphens")
            String key
    ) {}

    public record EnvironmentResponse(UUID id, String name, String key) {
        static EnvironmentResponse from(Environment env) {
            return new EnvironmentResponse(env.getId(), env.getName(), env.getKey());
        }
    }

    public record ProjectResponse(
            UUID id,
            UUID organizationId,
            String name,
            String key,
            OffsetDateTime createdAt,
            List<EnvironmentResponse> environments
    ) {
        static ProjectResponse from(Project p, List<Environment> envs) {
            return new ProjectResponse(
                    p.getId(), p.getOrganization().getId(), p.getName(), p.getKey(), p.getCreatedAt(),
                    envs.stream().map(EnvironmentResponse::from).toList());
        }
    }
}
