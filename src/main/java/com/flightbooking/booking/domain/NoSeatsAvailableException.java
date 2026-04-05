package com.flightbooking.booking.domain;

public class NoSeatsAvailableException extends RuntimeException {

    public NoSeatsAvailableException(String flightNumber, int requestedSeats, int availableSeats) {
        super("Flight " + flightNumber + " cannot book " + requestedSeats + " seat(s); only " + availableSeats + " left.");
    }
}
