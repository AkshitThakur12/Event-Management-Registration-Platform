package com.eventplatform.event.dto;

import java.util.List;

public record OrgDashboardResponse(
        long totalEvents,
        long activeEvents,
        long totalRegistrations,
        List<EventSummaryResponse> upcomingEvents,
        List<EventSummaryResponse> pastEvents,
        List<RecentRegistrationResponse> recentRegistrations
) {
}
