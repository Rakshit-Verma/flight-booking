package com.flightbooking.booking.dto;

import com.flightbooking.booking.model.Booking;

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
