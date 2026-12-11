package com.eventplatform.event.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Map;
import java.util.UUID;

public record RegistrationRequest(
        @NotNull UUID ticketCategoryId,
        @NotBlank String participantName,
        @NotBlank @Email String participantEmail,
        String participantPhone,
        Map<String, Object> formResponses
) {}
