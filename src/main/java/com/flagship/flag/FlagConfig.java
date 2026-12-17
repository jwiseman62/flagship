package com.flagship.flag;

import com.flagship.project.Environment;
import jakarta.persistence.*;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * The state of one flag in one environment.
 * Week 1: just on/off. Week 3 adds targeting rules here.
 */
@Entity
@Table(name = "flag_configs")
public class FlagConfig {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "flag_id")
    private Flag flag;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "environment_id")
    private Environment environment;

    @Column(nullable = false)
    private boolean enabled;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    protected FlagConfig() {}

    public FlagConfig(Flag flag, Environment environment) {
        this.id = UUID.randomUUID();
        this.flag = flag;
        this.environment = environment;
        this.enabled = false; // new flags are always off
        this.updatedAt = OffsetDateTime.now();
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
        this.updatedAt = OffsetDateTime.now();
    }

    public UUID getId() { return id; }
    public Flag getFlag() { return flag; }
    public Environment getEnvironment() { return environment; }
    public boolean isEnabled() { return enabled; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; }
}
