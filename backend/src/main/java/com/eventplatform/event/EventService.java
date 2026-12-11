package com.eventplatform.event;

import com.eventplatform.common.exception.ConflictException;
import com.eventplatform.common.exception.ResourceNotFoundException;
import com.eventplatform.event.dto.*;
import com.eventplatform.organization.Organization;
import com.eventplatform.organization.OrganizationRepository;
import com.eventplatform.registration.Registration;
import com.eventplatform.registration.RegistrationRepository;
import jakarta.mail.internet.MimeMessage;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.*;
import java.util.stream.Collectors;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class EventService {
    private final EventRepository events;
    private final TicketCategoryRepository categories;
    private final RegistrationRepository registrations;
    private final OrganizationRepository organizations;
    private final JavaMailSender mailSender;

    public EventService(EventRepository events, TicketCategoryRepository categories, RegistrationRepository registrations,
                        OrganizationRepository organizations, JavaMailSender mailSender) {
        this.events = events; this.categories = categories; this.registrations = registrations;
        this.organizations = organizations; this.mailSender = mailSender;
    }

    private Organization org(UUID id) { return organizations.findById(id).orElseThrow(() -> new ResourceNotFoundException("Organization not found")); }
    private Event owned(UUID id, UUID orgId) {
        Event event = events.findWithDetailsById(id).orElseThrow(() -> new ResourceNotFoundException("Event not found"));
        if (!event.getOrganization().getId().equals(orgId)) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Event belongs to another organization");
        return event;
    }
    private String slug(String title) { return EventSlugUtil.generateUniqueSlug(title, events::existsBySlug); }

    @Transactional
    public Event create(EventUpsertRequest request, UUID orgId) { Event event = new Event(); event.setOrganization(org(orgId)); event.setSlug(slug(request.title())); apply(event, request); return events.save(event); }
    @Transactional
    public Event update(UUID id, EventUpsertRequest request, UUID orgId) { Event event = owned(id, orgId); apply(event, request); return events.save(event); }
    private void apply(Event e, EventUpsertRequest r) {
        e.setTitle(r.title().trim()); e.setDescription(r.description()); e.setCategory(r.category()); e.setEventDate(r.eventDate());
        e.setStartTime(r.startTime()); e.setEndTime(r.endTime()); e.setMode(r.mode()); e.setVenueDetails(r.venueDetails());
        e.setOrganizerName(r.organizerName()); e.setContactEmail(r.contactEmail()); e.setContactPhone(r.contactPhone());
        e.setBannerUrl(r.bannerUrl()); e.setLogoUrl(r.logoUrl()); e.setPromoVideoUrl(r.promoVideoUrl()); e.setMaxCapacity(r.maxCapacity());
        e.setRegStartAt(r.regStartAt()); e.setRegEndAt(r.regEndAt());
        e.setPageConfig(r.pageConfig() == null ? EventDefaultsFactory.createDefaultPageConfig(r.title(), r.description(), r.venueDetails()) : r.pageConfig());
        e.setFormSchema(r.formSchema() == null ? EventDefaultsFactory.createDefaultFormSchema() : r.formSchema());
        if (r.ticketCategories() != null) { e.getTicketCategories().clear(); r.ticketCategories().forEach(c -> { TicketCategory t = new TicketCategory(); t.setName(c.name()); t.setDescription(c.description()); t.setTotalQuantity(c.totalQuantity()); t.setPrice(c.price()); t.setBookedCount(0); e.addTicketCategory(t); }); }
    }
    @Transactional(readOnly = true) public List<Event> list(UUID orgId) { return events.findAllByOrganizationIdOrderByCreatedAtDesc(orgId); }
    @Transactional(readOnly = true) public Event detail(UUID id, UUID orgId) { return owned(id, orgId); }
    @Transactional public void delete(UUID id, UUID orgId) { events.delete(owned(id, orgId)); }
    @Transactional public Event status(UUID id, EventStatus status, UUID orgId) { Event e = owned(id, orgId); e.setStatus(status); return e; }

    @Transactional(readOnly = true)
    public OrgDashboardResponse dashboard(UUID orgId) {
        List<Event> all = list(orgId); OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        List<EventSummaryResponse> upcoming = all.stream().filter(e -> e.getEventDate() != null && !e.getEventDate().isBefore(now.toLocalDate())).map(EventSummaryResponse::from).toList();
        List<EventSummaryResponse> past = all.stream().filter(e -> e.getEventDate() == null || e.getEventDate().isBefore(now.toLocalDate())).map(EventSummaryResponse::from).toList();
        return new OrgDashboardResponse(all.size(), all.stream().filter(e -> e.getStatus() == EventStatus.PUBLISHED).count(), registrations.countByEventOrganizationId(orgId), upcoming, past, registrations.findByEventOrganizationIdOrderByRegisteredAtDesc(orgId, PageRequest.of(0, 5)).stream().map(RecentRegistrationResponse::from).toList());
    }

    @Transactional(readOnly = true)
    public PublicEventResponse publicEvent(String slug) {
        Event e = events.findWithDetailsBySlug(slug).orElseThrow(() -> new ResourceNotFoundException("Event not found"));
        if (e.getStatus() != EventStatus.PUBLISHED && e.getStatus() != EventStatus.CLOSED) throw new ResourceNotFoundException("Event not found");
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC); int booked = e.getTicketCategories().stream().mapToInt(TicketCategory::getBookedCount).sum();
        boolean open = e.getStatus() == EventStatus.PUBLISHED && (e.getMaxCapacity() == null || booked < e.getMaxCapacity()) && e.getTicketCategories().stream().anyMatch(t -> t.getBookedCount() < t.getTotalQuantity()) && (e.getRegStartAt() == null || !now.isBefore(e.getRegStartAt())) && (e.getRegEndAt() == null || !now.isAfter(e.getRegEndAt()));
        List<Map<String, Object>> cats = e.getTicketCategories().stream().map(t -> Map.<String, Object>of("id", t.getId(), "name", t.getName(), "description", t.getDescription() == null ? "" : t.getDescription(), "totalQuantity", t.getTotalQuantity(), "bookedCount", t.getBookedCount(), "remainingSeats", Math.max(0, t.getTotalQuantity() - t.getBookedCount()), "price", t.getPrice())).toList();
        return new PublicEventResponse(EventDetailResponse.from(e), open, cats);
    }

    @Transactional(readOnly = true)
    public List<Event> publishedEvents() { return events.findAllByStatus(EventStatus.PUBLISHED); }

    @Transactional
    public RegistrationResponse register(String slug, RegistrationRequest request) {
        Event e = events.findWithDetailsBySlug(slug).orElseThrow(() -> new ResourceNotFoundException("Event not found"));
        PublicEventResponse publicEvent = publicEvent(slug); if (!publicEvent.isRegistrationOpen()) throw new ConflictException("Registration is closed");
        TicketCategory t = categories.findLockedById(request.ticketCategoryId()).orElseThrow(() -> new ResourceNotFoundException("Ticket category not found"));
        if (!t.getEvent().getId().equals(e.getId()) || t.getBookedCount() >= t.getTotalQuantity()) throw new ConflictException("Ticket category is sold out");
        int total = e.getTicketCategories().stream().mapToInt(TicketCategory::getBookedCount).sum(); if (e.getMaxCapacity() != null && total >= e.getMaxCapacity()) throw new ConflictException("Event is full");
        validateRequired(e.getFormSchema(), request.formResponses()); t.setBookedCount(t.getBookedCount() + 1);
        Registration r = new Registration(); r.setEvent(e); r.setTicketCategory(t); r.setParticipantName(request.participantName().trim()); r.setParticipantEmail(request.participantEmail().trim()); r.setParticipantPhone(request.participantPhone()); r.setFormResponses(request.formResponses() == null ? new LinkedHashMap<>() : request.formResponses()); r.setRegistrationCode("EVT-" + (e.getEventDate() == null ? "2026" : e.getEventDate().getYear()) + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase()); Registration saved = registrations.save(r); sendEmail(saved); return RegistrationResponse.from(saved);
    }
    private void validateRequired(List<Map<String,Object>> schema, Map<String,Object> values) { for (Map<String,Object> field : schema) if (Boolean.TRUE.equals(field.get("required")) && (values == null || values.get(field.get("id")) == null || values.get(field.get("id")).toString().isBlank())) throw new ConflictException("Required field missing: " + field.get("label")); }
    private void sendEmail(Registration r) { try { if (r.getParticipantEmail() == null || mailSender == null) return; MimeMessage message = mailSender.createMimeMessage(); MimeMessageHelper helper = new MimeMessageHelper(message, false); helper.setTo(r.getParticipantEmail()); helper.setSubject("Registration confirmed: " + r.getEvent().getTitle()); helper.setText("Your registration code is " + r.getRegistrationCode()); mailSender.send(message); } catch (Exception ignored) {} }
    @Transactional(readOnly = true) public List<Registration> registrations(UUID eventId, UUID orgId, String search, UUID categoryId, String date) { Event e = owned(eventId, orgId); return registrations.findByEventIdOrderByRegisteredAtDesc(e.getId()).stream().filter(r -> search == null || (r.getParticipantName()+" "+r.getParticipantEmail()+" "+Objects.toString(r.getParticipantPhone(), "")).toLowerCase().contains(search.toLowerCase())).filter(r -> categoryId == null || r.getTicketCategory().getId().equals(categoryId)).filter(r -> date == null || r.getRegisteredAt().toLocalDate().toString().equals(date)).toList(); }
}
