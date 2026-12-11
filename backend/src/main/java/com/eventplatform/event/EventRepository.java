package com.eventplatform.event;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventRepository extends JpaRepository<Event, UUID> {

    boolean existsBySlug(String slug);

    @EntityGraph(attributePaths = {"ticketCategories", "organization"})
    List<Event> findAllByOrganizationIdOrderByCreatedAtDesc(UUID organizationId);

    @EntityGraph(attributePaths = {"ticketCategories", "organization"})
    Optional<Event> findWithDetailsById(UUID id);

    @EntityGraph(attributePaths = {"ticketCategories", "organization"})
    Optional<Event> findWithDetailsBySlug(String slug);

    @EntityGraph(attributePaths = {"ticketCategories", "organization"})
    List<Event> findAllByStatus(EventStatus status);

    long countByOrganizationId(UUID organizationId);

    long countByOrganizationIdAndStatus(UUID organizationId, EventStatus status);
}
