package com.eventplatform.event.dto;

import com.eventplatform.registration.Registration;
import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;

public record RegistrationResponse(UUID id, String registrationCode, UUID eventId, String eventTitle,
                                   UUID ticketCategoryId, String ticketCategoryName, String participantName,
                                   String participantEmail, String participantPhone, Map<String, Object> formResponses,
                                   OffsetDateTime registeredAt) {
    public static RegistrationResponse from(Registration r) {
        return new RegistrationResponse(r.getId(), r.getRegistrationCode(), r.getEvent().getId(), r.getEvent().getTitle(),
                r.getTicketCategory().getId(), r.getTicketCategory().getName(), r.getParticipantName(),
                r.getParticipantEmail(), r.getParticipantPhone(), r.getFormResponses(), r.getRegisteredAt());
    }
}
