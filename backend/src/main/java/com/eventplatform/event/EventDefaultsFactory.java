package com.eventplatform.event;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class EventDefaultsFactory {

    private EventDefaultsFactory() {
    }

    public static Map<String, Object> createDefaultPageConfig(
            String title,
            String description,
            String venueDetails
    ) {
        Map<String, Object> sections = new LinkedHashMap<>();
        sections.put("hero", mapOf(
                "enabled", true,
                "title", title != null ? title : "",
                "subtitle", "Join us for an unforgettable experience.",
                "ctaText", "Register Now",
                "showBanner", true,
                "showCountdown", true
        ));
        sections.put("about", mapOf(
                "enabled", true,
                "heading", "About the Event",
                "content", description != null ? description : ""
        ));
        sections.put("schedule", mapOf(
                "enabled", true,
                "heading", "Event Schedule",
                "items", new ArrayList<>()
        ));
        sections.put("speakers", mapOf(
                "enabled", false,
                "heading", "Speakers & Guests",
                "items", new ArrayList<>()
        ));
        sections.put("tickets", mapOf(
                "enabled", true,
                "heading", "Tickets & Passes",
                "showRemainingSeats", true
        ));
        sections.put("venue", mapOf(
                "enabled", true,
                "heading", "Venue & Logistics",
                "details", venueDetails != null ? venueDetails : "",
                "mapUrl", ""
        ));
        sections.put("faq", mapOf(
                "enabled", false,
                "heading", "Frequently Asked Questions",
                "items", new ArrayList<>()
        ));

        Map<String, Object> config = new LinkedHashMap<>();
        config.put("theme", mapOf(
                "primaryColor", "#4f46e5",
                "accentColor", "#0ea5e9"
        ));
        config.put("sections", sections);
        return config;
    }

    public static List<Map<String, Object>> createDefaultFormSchema() {
        List<Map<String, Object>> fields = new ArrayList<>();
        fields.add(mapOf(
                "id", "affiliation",
                "label", "Company / University",
                "type", "text",
                "required", false,
                "placeholder", "Where do you work or study?"
        ));
        fields.add(mapOf(
                "id", "designation",
                "label", "Role / Title",
                "type", "text",
                "required", false,
                "placeholder", "e.g., Software Engineer, Student"
        ));
        fields.add(mapOf(
                "id", "notes",
                "label", "Special Requirements",
                "type", "textarea",
                "required", false,
                "placeholder", "Dietary, accessibility, or other notes"
        ));
        return fields;
    }

    private static Map<String, Object> mapOf(Object... entries) {
        Map<String, Object> map = new LinkedHashMap<>();
        for (int i = 0; i < entries.length; i += 2) {
            map.put((String) entries[i], entries[i + 1]);
        }
        return map;
    }
}
