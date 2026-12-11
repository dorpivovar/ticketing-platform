package com.ticketing.ticketing_service.event;

import com.ticketing.ticketing_service.event.dto.EventResponse;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface EventRepository extends JpaRepository<Event, UUID> {
    List<Event> findAllByStatus(EventStatus status);
}
