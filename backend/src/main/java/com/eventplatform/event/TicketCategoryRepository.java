package com.eventplatform.event;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import java.util.Optional;
import org.springframework.data.repository.query.Param;

public interface TicketCategoryRepository extends JpaRepository<TicketCategory, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select t from TicketCategory t join fetch t.event where t.id = :id")
    Optional<TicketCategory> findLockedById(@Param("id") UUID id);
}
