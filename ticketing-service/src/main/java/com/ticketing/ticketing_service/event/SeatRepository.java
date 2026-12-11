package com.ticketing.ticketing_service.event;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SeatRepository extends JpaRepository<Seat, UUID> {
    List<Seat> findAllByEventIdOrderBySectorAscRowNumAscSeatNumAsc(UUID eventId);

    boolean existsByEventId(UUID eventId);
}
