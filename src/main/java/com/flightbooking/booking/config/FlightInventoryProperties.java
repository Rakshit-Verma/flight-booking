package com.flightbooking.booking.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

@ConfigurationProperties(prefix = "booking")
public class FlightInventoryProperties {

    private List<FlightConfig> flights = new ArrayList<>();

    public List<FlightConfig> getFlights() {
        return flights;
    }

    public void setFlights(List<FlightConfig> flights) {
        this.flights = flights;
    }

    public static class FlightConfig {
        private String number;
        private int capacity;

        public String getNumber() {
            return number;
        }

        public void setNumber(String number) {
            this.number = number;
        }

        public int getCapacity() {
            return capacity;
        }

        public void setCapacity(int capacity) {
            this.capacity = capacity;
        }
    }
}
