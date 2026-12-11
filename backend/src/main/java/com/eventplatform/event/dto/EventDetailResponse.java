package com.eventplatform.event.dto;

import com.eventplatform.event.Event;
import com.eventplatform.event.EventMode;
import com.eventplatform.event.EventStatus;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public record EventDetailResponse(
        UUID id,
        UUID orgId,
        String title,
        String slug,
        String description,
        String category,
        LocalDate eventDate,
        LocalTime startTime,
        LocalTime endTime,
        EventMode mode,
        String venueDetails,
        String organizerName,
        String contactEmail,
        String contactPhone,
        String bannerUrl,
        String logoUrl,
        String promoVideoUrl,
        EventStatus status,
        Integer maxCapacity,
        int totalBookedCount,
        int totalTicketCapacity,
        OffsetDateTime regStartAt,
        OffsetDateTime regEndAt,
        Map<String, Object> pageConfig,
        List<Map<String, Object>> formSchema,
        List<TicketCategoryResponse> ticketCategories,
        OffsetDateTime createdAt
) {
    public static EventDetailResponse from(Event event) {
        List<TicketCategoryResponse> categories = event.getTicketCategories().stream()
                .map(TicketCategoryResponse::from)
                .toList();
        int bookedSum = categories.stream()
                .mapToInt(TicketCategoryResponse::bookedCount)
                .sum();
        int capacitySum = categories.stream()
                .mapToInt(TicketCategoryResponse::totalQuantity)
                .sum();

        return new EventDetailResponse(
                event.getId(),
                event.getOrganization().getId(),
                event.getTitle(),
                event.getSlug(),
                event.getDescription(),
                event.getCategory(),
                event.getEventDate(),
                event.getStartTime(),
                event.getEndTime(),
                event.getMode(),
                event.getVenueDetails(),
                event.getOrganizerName(),
                event.getContactEmail(),
                event.getContactPhone(),
                event.getBannerUrl(),
                event.getLogoUrl(),
                event.getPromoVideoUrl(),
                event.getStatus(),
                event.getMaxCapacity(),
                bookedSum,
                capacitySum,
                event.getRegStartAt(),
                event.getRegEndAt(),
                event.getPageConfig(),
                event.getFormSchema(),
                categories,
                event.getCreatedAt()
        );
    }
}
