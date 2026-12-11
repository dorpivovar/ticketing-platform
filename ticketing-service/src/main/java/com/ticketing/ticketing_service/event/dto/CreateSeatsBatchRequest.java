package com.ticketing.ticketing_service.event.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record CreateSeatsBatchRequest(
        @NotBlank @Size(max = 50) String sector,
        @NotNull @Max(100) @Min(1) Integer rowCount,
        @NotNull @Max(100) @Min(1) Integer seatsPerRow,
        @NotNull @DecimalMin(value = "0.01") BigDecimal price
        ) {
}
