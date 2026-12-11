package com.eventplatform.event.dto;

import com.eventplatform.event.Event;
import com.eventplatform.event.EventMode;
import com.eventplatform.event.EventStatus;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record EventSummaryResponse(
        UUID id,
        String title,
        String slug,
        String category,
        LocalDate eventDate,
        LocalTime startTime,
        LocalTime endTime,
        EventMode mode,
        String venueDetails,
        String bannerUrl,
        String logoUrl,
        EventStatus status,
        Integer maxCapacity,
        int totalBookedCount,
        int totalTicketCapacity,
        OffsetDateTime regStartAt,
        OffsetDateTime regEndAt,
        OffsetDateTime createdAt,
        List<TicketCategoryResponse> ticketCategories
) {
    public static EventSummaryResponse from(Event event) {
        List<TicketCategoryResponse> categories = event.getTicketCategories().stream()
                .map(TicketCategoryResponse::from)
                .toList();
        int bookedSum = categories.stream()
                .mapToInt(TicketCategoryResponse::bookedCount)
                .sum();
        int capacitySum = categories.stream()
                .mapToInt(TicketCategoryResponse::totalQuantity)
                .sum();

        return new EventSummaryResponse(
                event.getId(),
                event.getTitle(),
                event.getSlug(),
                event.getCategory(),
                event.getEventDate(),
                event.getStartTime(),
                event.getEndTime(),
                event.getMode(),
                event.getVenueDetails(),
                event.getBannerUrl(),
                event.getLogoUrl(),
                event.getStatus(),
                event.getMaxCapacity(),
                bookedSum,
                capacitySum,
                event.getRegStartAt(),
                event.getRegEndAt(),
                event.getCreatedAt(),
                categories
        );
    }
}
