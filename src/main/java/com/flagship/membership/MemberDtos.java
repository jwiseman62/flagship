package com.flagship.membership;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.OffsetDateTime;
import java.util.UUID;

public final class MemberDtos {

    private MemberDtos() {}

    /** Week 2: the person must already have an account. Email invites come later. */
    public record AddMemberRequest(@NotBlank @Email String email, @NotNull Role role) {}

    public record UpdateRoleRequest(@NotNull Role role) {}

    public record MemberResponse(UUID userId, String email, String displayName, Role role, OffsetDateTime joinedAt) {
        static MemberResponse from(Membership m) {
            return new MemberResponse(m.getUser().getId(), m.getUser().getEmail(),
                    m.getUser().getDisplayName(), m.getRole(), m.getCreatedAt());
        }
    }
}