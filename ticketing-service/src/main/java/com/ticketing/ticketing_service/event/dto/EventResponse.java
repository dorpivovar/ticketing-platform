package com.ticketing.ticketing_service.event.dto;

import com.ticketing.ticketing_service.event.EventStatus;

import java.time.Instant;
import java.util.UUID;

public record EventResponse(
        UUID id,
        UUID organizerId,
        String title,
        String description,
        String venue,
        Instant startsAt,
        EventStatus status
        ) {
}
