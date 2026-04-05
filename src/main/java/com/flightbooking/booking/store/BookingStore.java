package com.flightbooking.booking.store;

import com.flightbooking.booking.model.Booking;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class BookingStore {

    private final Map<String, Booking> bookings = new ConcurrentHashMap<>();

    public void save(Booking booking) {
        bookings.put(booking.id(), booking);
    }

    public void clear() {
        bookings.clear();
    }
}
