package com.flagship.apikey;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.OffsetDateTime;
import java.util.UUID;

public final class ApiKeyDtos {

    private ApiKeyDtos() {}

    public record CreateApiKeyRequest(
            @NotBlank String environment,          // environment key, e.g. "production"
            @NotBlank @Size(max = 100) String name // e.g. "Checkout backend"
    ) {}

    /** Returned once, at creation. The full key can never be retrieved again. */
    public record CreatedApiKeyResponse(
            UUID id, String name, String environment, String key, String keyPrefix, OffsetDateTime createdAt) {}

    public record ApiKeyResponse(
            UUID id, String name, String environment, String keyPrefix,
            boolean revoked, OffsetDateTime createdAt, OffsetDateTime lastUsedAt) {
        static ApiKeyResponse from(ApiKey key) {
            return new ApiKeyResponse(key.getId(), key.getName(), key.getEnvironment().getKey(),
                    key.getKeyPrefix(), key.isRevoked(), key.getCreatedAt(), key.getLastUsedAt());
        }
    }
}