package com.flagship.apikey;

import com.flagship.project.Environment;
import jakarta.persistence.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "api_keys")
public class ApiKey {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "environment_id")
    private Environment environment;

    @Column(nullable = false)
    private String name;

    /** First characters of the key, safe to show in the UI ("fs_Ab3dE..."). */
    @Column(name = "key_prefix", nullable = false)
    private String keyPrefix;

    /** SHA-256 hex of the full key. The key itself is never stored. */
    @Column(name = "key_hash", nullable = false, unique = true)
    private String keyHash;

    @Column(nullable = false)
    private boolean revoked;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @Column(name = "last_used_at")
    private OffsetDateTime lastUsedAt;

    protected ApiKey() {}

    public ApiKey(Environment environment, String name, String keyPrefix, String keyHash) {
        this.id = UUID.randomUUID();
        this.environment = environment;
        this.name = name;
        this.keyPrefix = keyPrefix;
        this.keyHash = keyHash;
        this.revoked = false;
        this.createdAt = OffsetDateTime.now();
    }

    public void markUsed() {
        this.lastUsedAt = OffsetDateTime.now();
    }

    public void revoke() {
        this.revoked = true;
    }

    public UUID getId() { return id; }
    public Environment getEnvironment() { return environment; }
    public String getName() { return name; }
    public String getKeyPrefix() { return keyPrefix; }
    public String getKeyHash() { return keyHash; }
    public boolean isRevoked() { return revoked; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public OffsetDateTime getLastUsedAt() { return lastUsedAt; }
}