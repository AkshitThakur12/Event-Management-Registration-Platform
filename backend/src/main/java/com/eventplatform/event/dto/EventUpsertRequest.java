package com.eventplatform.event.dto;

import com.eventplatform.event.EventMode;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

public record EventUpsertRequest(
        @NotBlank(message = "Event title is required")
        @Size(max = 255, message = "Event title must not exceed 255 characters")
        String title,

        String description,

        @Size(max = 100, message = "Category must not exceed 100 characters")
        String category,

        LocalDate eventDate,
        LocalTime startTime,
        LocalTime endTime,
        EventMode mode,
        String venueDetails,

        @Size(max = 255, message = "Organizer name must not exceed 255 characters")
        String organizerName,

        @Email(message = "Contact email must be valid")
        @Size(max = 255, message = "Contact email must not exceed 255 characters")
        String contactEmail,

        @Size(max = 50, message = "Contact phone must not exceed 50 characters")
        String contactPhone,

        String bannerUrl,
        String logoUrl,
        String promoVideoUrl,

        @Min(value = 1, message = "Max capacity must be at least 1")
        Integer maxCapacity,

        OffsetDateTime regStartAt,
        OffsetDateTime regEndAt,

        Map<String, Object> pageConfig,
        List<Map<String, Object>> formSchema,

        @Valid
        List<TicketCategoryRequest> ticketCategories
) {
}
