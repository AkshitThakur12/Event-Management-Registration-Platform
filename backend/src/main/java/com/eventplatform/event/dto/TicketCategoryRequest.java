package com.eventplatform.event.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public record TicketCategoryRequest(
        UUID id,

        @NotBlank(message = "Ticket category name is required")
        @Size(max = 255, message = "Ticket category name must not exceed 255 characters")
        String name,

        String description,

        @NotNull(message = "Ticket quantity is required")
        @Min(value = 1, message = "Ticket quantity must be at least 1")
        Integer totalQuantity
) {
}
