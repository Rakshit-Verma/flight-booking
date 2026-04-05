package com.flightbooking.booking.store;

import com.flightbooking.booking.config.FlightInventoryProperties;
import com.flightbooking.booking.model.Flight;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class FlightStore {

    private final FlightInventoryProperties properties;
    private final Map<String, Flight> flights = new ConcurrentHashMap<>();

    public FlightStore(FlightInventoryProperties properties) {
        this.properties = properties;
        reset();
    }

    public Flight get(String flightNumber) {
        return flights.get(flightNumber);
    }

    public void reset() {
        flights.clear();
        for (FlightInventoryProperties.FlightConfig flight : properties.getFlights()) {
            flights.put(flight.getNumber(), new Flight(flight.getNumber(), flight.getCapacity()));
        }
    }
}
