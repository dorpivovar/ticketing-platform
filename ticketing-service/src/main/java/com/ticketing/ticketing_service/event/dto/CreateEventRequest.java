package com.ticketing.ticketing_service.event.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.UUID;

public record CreateEventRequest(
        @NotNull UUID organizerId,
        @NotBlank @Size(max = 255) String title,
        String description,
        @NotBlank @Size(max = 255) String venue,
        @NotNull @Future Instant startsAt
) {
}
