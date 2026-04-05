package com.flightbooking.booking.model;

import com.flightbooking.booking.exception.NoSeatsAvailableException;

public class Flight {
    private final String flightNumber;
    private final int capacity;
    private int bookedSeats;

    public Flight(String flightNumber, int capacity) {
        this.flightNumber = flightNumber;
        this.capacity = capacity;
    }

    public String flightNumber() {
        return flightNumber;
    }

    public int capacity() {
        return capacity;
    }

    public int bookedSeats() {
        return bookedSeats;
    }

    public int availableSeats() {
        return capacity - bookedSeats;
    }

    public void reserveSeats(int seatCount) {
        if (availableSeats() < seatCount) {
            throw new NoSeatsAvailableException(flightNumber, seatCount, availableSeats());
        }
        bookedSeats += seatCount;
    }
}
