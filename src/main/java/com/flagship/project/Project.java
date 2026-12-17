package com.flagship.project;

import com.flagship.organization.Organization;
import jakarta.persistence.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "projects")
public class Project {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "organization_id")
    private Organization organization;

    @Column(nullable = false)
    private String name;

    @Column(name = "project_key", nullable = false)
    private String key;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    protected Project() {}

    public Project(Organization organization, String name, String key) {
        this.id = UUID.randomUUID();
        this.organization = organization;
        this.name = name;
        this.key = key;
        this.createdAt = OffsetDateTime.now();
    }

    public UUID getId() { return id; }
    public Organization getOrganization() { return organization; }
    public String getName() { return name; }
    public String getKey() { return key; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
}
