package com.flightbooking.booking.model;

public record Booking(
        String id,
        String flightNumber,
        String passengerName,
        int seatCount
) {
}
