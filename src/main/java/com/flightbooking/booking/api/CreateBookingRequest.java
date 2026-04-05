package com.flightbooking.booking.api;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record CreateBookingRequest(
        @NotBlank String flightNumber,
        @NotBlank String passengerName,
        @Min(1) int seatCount
) {
}
