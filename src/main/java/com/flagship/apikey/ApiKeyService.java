package com.flagship.apikey;

import com.flagship.apikey.ApiKeyDtos.ApiKeyResponse;
import com.flagship.apikey.ApiKeyDtos.CreateApiKeyRequest;
import com.flagship.apikey.ApiKeyDtos.CreatedApiKeyResponse;
import com.flagship.common.NotFoundException;
import com.flagship.project.Environment;
import com.flagship.project.ProjectService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class ApiKeyService {

    private static final String KEY_PREFIX = "fs_";
    private static final int PREFIX_LENGTH = 10;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final ApiKeyRepository keys;
    private final ProjectService projectService;

    public ApiKeyService(ApiKeyRepository keys, ProjectService projectService) {
        this.keys = keys;
        this.projectService = projectService;
    }

    @Transactional
    public CreatedApiKeyResponse create(UUID projectId, CreateApiKeyRequest request) {
        Environment env = projectService.getEnvironment(projectId, request.environment());

        byte[] random = new byte[32]; // 256 bits of randomness
        RANDOM.nextBytes(random);
        String rawKey = KEY_PREFIX + Base64.getUrlEncoder().withoutPadding().encodeToString(random);

        ApiKey key = keys.save(new ApiKey(env, request.name(), rawKey.substring(0, PREFIX_LENGTH), sha256(rawKey)));
        return new CreatedApiKeyResponse(key.getId(), key.getName(), env.getKey(), rawKey,
                key.getKeyPrefix(), key.getCreatedAt());
    }

    @Transactional(readOnly = true)
    public List<ApiKeyResponse> list(UUID projectId) {
        return keys.findByEnvironmentProjectIdOrderByCreatedAtAsc(projectId).stream()
                .map(ApiKeyResponse::from)
                .toList();
    }

    @Transactional
    public void revoke(UUID projectId, UUID keyId) {
        keys.findByIdAndEnvironmentProjectId(keyId, projectId)
                .orElseThrow(() -> new NotFoundException("API key " + keyId + " not found"))
                .revoke();
    }

    /** Called on every SDK request. Returns empty for unknown or revoked keys. */
    @Transactional
    public Optional<ApiKeyPrincipal> authenticate(String rawKey) {
        return keys.findByKeyHashAndRevokedFalse(sha256(rawKey)).map(key -> {
            key.markUsed();
            return new ApiKeyPrincipal(key.getId(), key.getEnvironment().getId(),
                    key.getEnvironment().getProject().getId());
        });
    }

    /**
     * SHA-256, not BCrypt: API keys are long random strings (unlike passwords),
     * so a fast hash is safe, and it lets us look the key up by its hash.
     */
    static String sha256(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }
}