package com.flagship.membership;

import com.flagship.organization.Organization;
import com.flagship.user.User;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "memberships")
public class Membership {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "organization_id")
    private Organization organization;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR) // plain VARCHAR column, not a database enum type
    @Column(nullable = false)
    private Role role;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    protected Membership() {}

    public Membership(User user, Organization organization, Role role) {
        this.id = UUID.randomUUID();
        this.user = user;
        this.organization = organization;
        this.role = role;
        this.createdAt = OffsetDateTime.now();
    }

    public void changeRole(Role role) {
        this.role = role;
    }

    public UUID getId() { return id; }
    public User getUser() { return user; }
    public Organization getOrganization() { return organization; }
    public Role getRole() { return role; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
}