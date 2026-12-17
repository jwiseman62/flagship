package com.flagship.apikey;

import java.util.UUID;

/** Who is calling the SDK API: one key, scoped to one environment of one project. */
public record ApiKeyPrincipal(UUID keyId, UUID environmentId, UUID projectId) {}