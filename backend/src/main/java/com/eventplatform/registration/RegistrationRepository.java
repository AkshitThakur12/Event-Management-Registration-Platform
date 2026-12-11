package com.eventplatform.registration;

import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.OffsetDateTime;
import java.util.Optional;

public interface RegistrationRepository extends JpaRepository<Registration, UUID> {

    long countByEventOrganizationId(UUID organizationId);

    @EntityGraph(attributePaths = {"event", "ticketCategory"})
    List<Registration> findByEventOrganizationIdOrderByRegisteredAtDesc(UUID organizationId, Pageable pageable);

    void deleteAllByEventId(UUID eventId);

    List<Registration> findByEventIdOrderByRegisteredAtDesc(UUID eventId);

    long countByEventId(UUID eventId);

    long countByEventIdAndRegisteredAtBetween(UUID eventId, OffsetDateTime from, OffsetDateTime to);

    Optional<Registration> findFirstByRegistrationCode(String registrationCode);
}
