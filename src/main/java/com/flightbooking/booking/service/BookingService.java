package com.flightbooking.booking.service;

import com.flightbooking.booking.exception.FlightNotFoundException;
import com.flightbooking.booking.model.Booking;
import com.flightbooking.booking.model.Flight;
import com.flightbooking.booking.store.BookingStore;
import com.flightbooking.booking.store.FlightStore;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class BookingService {

    private final FlightStore flightStore;
    private final BookingStore bookingStore;

    public BookingService(FlightStore flightStore, BookingStore bookingStore) {
        this.flightStore = flightStore;
        this.bookingStore = bookingStore;
    }

    public Booking createBooking(String flightNumber, String passengerName, int seatCount) {
        Flight flight = flightStore.get(flightNumber);
        if (flight == null) {
            throw new FlightNotFoundException(flightNumber);
        }

        synchronized (flight) {
            flight.reserveSeats(seatCount);
            Booking booking = new Booking(UUID.randomUUID().toString(), flightNumber, passengerName, seatCount);
            bookingStore.save(booking);
            return booking;
        }
    }
}
