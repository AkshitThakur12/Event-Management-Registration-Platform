package com.eventplatform.event.dto;

import com.eventplatform.event.TicketCategory;
import java.util.UUID;
import java.math.BigDecimal;

public record TicketCategoryResponse(
        UUID id,
        String name,
        String description,
        Integer totalQuantity,
        Integer bookedCount,
        Integer availableQuantity,
        BigDecimal price
) {
    public static TicketCategoryResponse from(TicketCategory tc) {
        int total = tc.getTotalQuantity() != null ? tc.getTotalQuantity() : 0;
        int booked = tc.getBookedCount() != null ? tc.getBookedCount() : 0;
        return new TicketCategoryResponse(
                tc.getId(),
                tc.getName(),
                tc.getDescription(),
                total,
                booked,
                Math.max(0, total - booked),
                tc.getPrice()
        );
    }
}
