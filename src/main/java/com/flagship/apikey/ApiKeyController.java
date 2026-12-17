package com.flagship.apikey;

import com.flagship.apikey.ApiKeyDtos.ApiKeyResponse;
import com.flagship.apikey.ApiKeyDtos.CreateApiKeyRequest;
import com.flagship.apikey.ApiKeyDtos.CreatedApiKeyResponse;
import com.flagship.membership.AccessService;
import com.flagship.membership.Role;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/** Managing SDK keys needs ADMIN. */
@RestController
@RequestMapping("/api/v1/projects/{projectId}/api-keys")
public class ApiKeyController {

    private final ApiKeyService service;
    private final AccessService access;

    public ApiKeyController(ApiKeyService service, AccessService access) {
        this.service = service;
        this.access = access;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CreatedApiKeyResponse create(@PathVariable UUID projectId, @Valid @RequestBody CreateApiKeyRequest request) {
        access.requireProjectRole(projectId, Role.ADMIN);
        return service.create(projectId, request);
    }

    @GetMapping
    public List<ApiKeyResponse> list(@PathVariable UUID projectId) {
        access.requireProjectRole(projectId, Role.ADMIN);
        return service.list(projectId);
    }

    @DeleteMapping("/{keyId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void revoke(@PathVariable UUID projectId, @PathVariable UUID keyId) {
        access.requireProjectRole(projectId, Role.ADMIN);
        service.revoke(projectId, keyId);
    }
}