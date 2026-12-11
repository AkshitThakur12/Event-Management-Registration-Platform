package com.eventplatform.auth.dto;

import com.eventplatform.organization.Organization;
import com.eventplatform.organization.Role;
import java.time.OffsetDateTime;
import java.util.UUID;

public record OrganizationResponse(
        UUID id,
        String name,
        String email,
        String phone,
        String logoUrl,
        String description,
        Role role,
        boolean isActive,
        OffsetDateTime createdAt
) {
    public static OrganizationResponse from(Organization organization) {
        return new OrganizationResponse(
                organization.getId(),
                organization.getName(),
                organization.getEmail(),
                organization.getPhone(),
                organization.getLogoUrl(),
                organization.getDescription(),
                organization.getRole(),
                organization.isActive(),
                organization.getCreatedAt()
        );
    }
}
