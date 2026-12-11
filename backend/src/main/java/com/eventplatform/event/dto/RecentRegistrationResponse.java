package com.eventplatform.event.dto;

import com.eventplatform.registration.Registration;
import java.time.OffsetDateTime;
import java.util.UUID;

public record RecentRegistrationResponse(
        UUID id,
        String registrationCode,
        UUID eventId,
        String eventTitle,
        UUID ticketCategoryId,
        String ticketCategoryName,
        String participantName,
        String participantEmail,
        OffsetDateTime registeredAt
) {
    public static RecentRegistrationResponse from(Registration registration) {
        return new RecentRegistrationResponse(
                registration.getId(),
                registration.getRegistrationCode(),
                registration.getEvent().getId(),
                registration.getEvent().getTitle(),
                registration.getTicketCategory().getId(),
                registration.getTicketCategory().getName(),
                registration.getParticipantName(),
                registration.getParticipantEmail(),
                registration.getRegisteredAt()
        );
    }
}
