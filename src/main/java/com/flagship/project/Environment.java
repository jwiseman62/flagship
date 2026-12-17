package com.flagship.project;

import jakarta.persistence.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "environments")
public class Environment {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "project_id")
    private Project project;

    @Column(nullable = false)
    private String name;

    @Column(name = "env_key", nullable = false)
    private String key;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    protected Environment() {}

    public Environment(Project project, String name, String key) {
        this.id = UUID.randomUUID();
        this.project = project;
        this.name = name;
        this.key = key;
        this.createdAt = OffsetDateTime.now();
    }

    public UUID getId() { return id; }
    public Project getProject() { return project; }
    public String getName() { return name; }
    public String getKey() { return key; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
}
