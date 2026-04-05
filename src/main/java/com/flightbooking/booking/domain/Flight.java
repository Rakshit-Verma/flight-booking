package com.flightbooking.booking.domain;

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

    public void reserveSeats(int seatCount) {
        bookedSeats += seatCount;
    }
}
