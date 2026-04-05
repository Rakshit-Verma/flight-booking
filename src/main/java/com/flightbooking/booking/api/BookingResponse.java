package com.flightbooking.booking.api;

import com.flightbooking.booking.domain.Booking;

public record BookingResponse(
        String bookingId,
        String flightNumber,
        String passengerName,
        int seatCount
) {

    public static BookingResponse from(Booking booking) {
        return new BookingResponse(
                booking.id(),
                booking.flightNumber(),
                booking.passengerName(),
                booking.seatCount()
        );
    }
}
