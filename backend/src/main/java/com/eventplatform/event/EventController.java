package com.eventplatform.event;

import com.eventplatform.event.dto.*;
import com.eventplatform.registration.Registration;
import com.eventplatform.security.OrganizationUserDetails;
import jakarta.validation.Valid;
import java.nio.charset.StandardCharsets;
import java.util.*;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
public class EventController {
    private final EventService service;
    public EventController(EventService service) { this.service = service; }
    private UUID org(Authentication a) { return ((OrganizationUserDetails) a.getPrincipal()).getId(); }
    @GetMapping("/api/org/dashboard") public OrgDashboardResponse dashboard(Authentication a) { return service.dashboard(org(a)); }
    @GetMapping("/api/org/events") public List<EventSummaryResponse> list(Authentication a) { return service.list(org(a)).stream().map(EventSummaryResponse::from).toList(); }
    @GetMapping("/api/org/events/{id}") public EventDetailResponse detail(@PathVariable UUID id, Authentication a) { return EventDetailResponse.from(service.detail(id, org(a))); }
    @PostMapping("/api/org/events") public EventDetailResponse create(@Valid @RequestBody EventUpsertRequest r, Authentication a) { return EventDetailResponse.from(service.create(r, org(a))); }
    @PutMapping("/api/org/events/{id}") public EventDetailResponse update(@PathVariable UUID id, @Valid @RequestBody EventUpsertRequest r, Authentication a) { return EventDetailResponse.from(service.update(id, r, org(a))); }
    @PatchMapping("/api/org/events/{id}/status") public EventDetailResponse status(@PathVariable UUID id, @Valid @RequestBody StatusChangeRequest r, Authentication a) { return EventDetailResponse.from(service.status(id, r.status(), org(a))); }
    @DeleteMapping("/api/org/events/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable UUID id, Authentication a) { service.delete(id, org(a)); }
    @GetMapping("/api/org/events/{id}/registrations") public List<RegistrationResponse> registrations(@PathVariable UUID id, @RequestParam(required=false) String search, @RequestParam(required=false) UUID categoryId, @RequestParam(required=false) String date, Authentication a) { return service.registrations(id, org(a), search, categoryId, date).stream().map(RegistrationResponse::from).toList(); }
    @GetMapping(value="/api/org/events/{id}/registrations/export", produces="text/csv") public ResponseEntity<byte[]> export(@PathVariable UUID id, Authentication a) { StringBuilder csv = new StringBuilder("code,name,email,phone,ticket,registeredAt,formResponses\n"); for (Registration r : service.registrations(id, org(a), null, null, null)) csv.append(row(r.getRegistrationCode())).append(',').append(row(r.getParticipantName())).append(',').append(row(r.getParticipantEmail())).append(',').append(row(r.getParticipantPhone())).append(',').append(row(r.getTicketCategory().getName())).append(',').append(row(r.getRegisteredAt().toString())).append(',').append(row(r.getFormResponses().toString())).append('\n'); return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=registrations.csv").contentType(MediaType.parseMediaType("text/csv")).body(csv.toString().getBytes(StandardCharsets.UTF_8)); }
    private String row(String value) { return "\"" + (value == null ? "" : value.replace("\"", "\"\"")) + "\""; }
    @GetMapping("/api/public/events/{slug}") public PublicEventResponse publicEvent(@PathVariable String slug) { return service.publicEvent(slug); }
    @GetMapping("/api/public/events") public List<EventSummaryResponse> publishedEvents() { return service.publishedEvents().stream().map(EventSummaryResponse::from).toList(); }
    @PostMapping("/api/public/events/{slug}/register") public RegistrationResponse register(@PathVariable String slug, @Valid @RequestBody RegistrationRequest r) { return service.register(slug, r); }
}
