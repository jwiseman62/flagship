package com.flagship.membership;

/**
 * Roles within an organization, highest first.
 *
 *  OWNER     – everything, including managing owners and (later) billing
 *  ADMIN     – manage members, projects and API keys
 *  DEVELOPER – create, edit and toggle flags
 *  VIEWER    – read-only
 */
public enum Role {
    OWNER(4),
    ADMIN(3),
    DEVELOPER(2),
    VIEWER(1);

    private final int rank;

    Role(int rank) {
        this.rank = rank;
    }

    public boolean atLeast(Role required) {
        return this.rank >= required.rank;
    }
}