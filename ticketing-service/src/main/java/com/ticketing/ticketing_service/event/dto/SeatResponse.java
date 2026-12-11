package com.ticketing.ticketing_service.event.dto;

import com.ticketing.ticketing_service.event.SeatStatus;

import java.math.BigDecimal;
import java.util.UUID;

public record SeatResponse(
        UUID id,
        String sector,
        Integer rowNum,
        Integer seatNum,
        BigDecimal price,
        SeatStatus status
) {
}