package com.eventplatform.admin;

import com.eventplatform.event.*;
import com.eventplatform.organization.*;
import java.util.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    private final OrganizationRepository organizations; private final EventRepository events;
    public AdminController(OrganizationRepository organizations, EventRepository events) { this.organizations = organizations; this.events = events; }
    @GetMapping("/overview") public Map<String,Object> overview() { return Map.of("organizations", organizations.findAll().stream().map(o -> Map.of("id", o.getId(), "name", o.getName(), "email", o.getEmail(), "isActive", o.isActive(), "role", o.getRole())).toList(), "events", events.findAll().stream().map(e -> Map.of("id", e.getId(), "title", e.getTitle(), "status", e.getStatus(), "organizationId", e.getOrganization().getId())).toList()); }
    @PatchMapping("/orgs/{id}/toggle-active") @Transactional public Map<String,Object> toggle(@PathVariable UUID id) { Organization o = organizations.findById(id).orElseThrow(); o.setActive(!o.isActive()); return Map.of("id", o.getId(), "isActive", o.isActive()); }
    @PatchMapping("/events/{id}/takedown") @Transactional public ResponseEntity<Void> takedown(@PathVariable UUID id) { Event e = events.findById(id).orElseThrow(); e.setStatus(EventStatus.CANCELLED); return ResponseEntity.noContent().build(); }
}
