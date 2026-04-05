package com.flightbooking.booking.domain;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class BookingService {

    private final Map<String, Flight> flights = new ConcurrentHashMap<>();
    private final Map<String, Booking> bookings = new ConcurrentHashMap<>();

    public BookingService() {
        flights.put("AI101", new Flight("AI101", 2));
        flights.put("BA202", new Flight("BA202", 3));
        flights.put("LH303", new Flight("LH303", 5));
    }

    public Booking createBooking(String flightNumber, String passengerName, int seatCount) {
        Flight flight = flights.get(flightNumber);
        if (flight == null) {
            throw new FlightNotFoundException(flightNumber);
        }

        synchronized (flight) {
            flight.reserveSeats(seatCount);
            Booking booking = new Booking(UUID.randomUUID().toString(), flightNumber, passengerName, seatCount);
            bookings.put(booking.id(), booking);
            return booking;
        }
    }
}
