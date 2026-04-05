package com.flightbooking.booking.domain;

public record Booking(
        String id,
        String flightNumber,
        String passengerName,
        int seatCount
) {
}
