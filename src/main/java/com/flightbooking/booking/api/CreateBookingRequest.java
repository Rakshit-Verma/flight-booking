package com.flightbooking.booking.api;

public record CreateBookingRequest(
        String flightNumber,
        String passengerName,
        int seatCount
) {
}
