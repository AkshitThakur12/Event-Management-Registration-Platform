package com.eventplatform.event.dto;

import com.eventplatform.event.EventStatus;
import jakarta.validation.constraints.NotNull;

public record EventStatusUpdateRequest(
        @NotNull(message = "Status is required")
        EventStatus status
) {
}
