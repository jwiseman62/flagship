package com.flagship.flag;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class FlagDtos {

    private FlagDtos() {}

    public record CreateFlagRequest(
            @NotBlank @Size(max = 100)
            @Pattern(regexp = "^[a-z0-9]+([-_][a-z0-9]+)*$",
                     message = "must be lowercase letters, numbers, hyphens or underscores")
            String key,
            @NotBlank @Size(max = 100) String name,
            @Size(max = 500) String description
    ) {}

    /** All fields optional: only the ones sent are changed. */
    public record UpdateFlagRequest(
            @Size(min = 1, max = 100) String name,
            @Size(max = 500) String description
    ) {}

    public record ToggleRequest(@NotNull Boolean enabled) {}

    public record FlagResponse(
            UUID id,
            String key,
            String name,
            String description,
            boolean archived,
            OffsetDateTime createdAt,
            OffsetDateTime updatedAt,
            Map<String, Boolean> environments   // e.g. {"development": true, "production": false}
    ) {
        static FlagResponse from(Flag flag, List<FlagConfig> configs) {
            Map<String, Boolean> envs = new LinkedHashMap<>();
            configs.forEach(c -> envs.put(c.getEnvironment().getKey(), c.isEnabled()));
            return new FlagResponse(flag.getId(), flag.getKey(), flag.getName(), flag.getDescription(),
                    flag.isArchived(), flag.getCreatedAt(), flag.getUpdatedAt(), envs);
        }
    }
}
