package com.eventplatform.event.dto;

import java.util.List;
import java.util.Map;

public record PublicEventResponse(EventDetailResponse event, boolean isRegistrationOpen, List<Map<String, Object>> ticketCategories) {}
