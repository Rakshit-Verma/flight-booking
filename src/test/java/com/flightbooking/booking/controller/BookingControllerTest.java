package com.flightbooking.booking.controller;

import com.flightbooking.booking.exception.NoSeatsAvailableException;
import com.flightbooking.booking.service.BookingService;
import com.flightbooking.booking.store.BookingStore;
import com.flightbooking.booking.store.FlightStore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class BookingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private FlightStore flightStore;

    @Autowired
    private BookingStore bookingStore;

    @Autowired
    private BookingService bookingService;

    @BeforeEach
    void resetState() {
        flightStore.reset();
        bookingStore.clear();
    }

    @Test
    void shouldCreateBookingWhenSeatsAreAvailable() throws Exception {
        mockMvc.perform(post("/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "flightNumber": "AI101",
                                  "passengerName": "Ava Patel",
                                  "seatCount": 1
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/bookings/")))
                .andExpect(jsonPath("$.bookingId", notNullValue()))
                .andExpect(jsonPath("$.flightNumber").value("AI101"))
                .andExpect(jsonPath("$.passengerName").value("Ava Patel"))
                .andExpect(jsonPath("$.seatCount").value(1));
    }

    @Test
    void shouldRejectBookingWhenFlightIsFull() throws Exception {
        String bookingPayload = """
                {
                  "flightNumber": "AI101",
                  "passengerName": "Passenger",
                  "seatCount": 1
                }
                """;

        mockMvc.perform(post("/bookings").contentType(MediaType.APPLICATION_JSON).content(bookingPayload))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/bookings").contentType(MediaType.APPLICATION_JSON).content(bookingPayload))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/bookings").contentType(MediaType.APPLICATION_JSON).content(bookingPayload))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message", containsString("only 0 left")));
    }

    @Test
    void shouldRejectUnknownFlight() throws Exception {
        mockMvc.perform(post("/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "flightNumber": "XX999",
                                  "passengerName": "Ava Patel",
                                  "seatCount": 1
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Flight XX999 was not found."));
    }

    @Test
    void shouldRejectInvalidInput() throws Exception {
        mockMvc.perform(post("/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "flightNumber": "",
                                  "passengerName": "",
                                  "seatCount": 0
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors.flightNumber").exists())
                .andExpect(jsonPath("$.errors.passengerName").exists())
                .andExpect(jsonPath("$.errors.seatCount").exists());
    }

    @Test
    void shouldRejectRequestWhenSeatCountExceedsRemainingCapacity() throws Exception {
        mockMvc.perform(post("/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "flightNumber": "BA202",
                                  "passengerName": "Ava Patel",
                                  "seatCount": 2
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "flightNumber": "BA202",
                                  "passengerName": "Noah Singh",
                                  "seatCount": 2
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message", containsString("only 1 left")));
    }

    @Test
    void shouldPreventOverbookingUnderConcurrentRequests() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(3);
        CountDownLatch ready = new CountDownLatch(3);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<Boolean>> futures = new ArrayList<>();

        try {
            for (int i = 0; i < 3; i++) {
                int passengerNumber = i;
                futures.add(executor.submit(() -> {
                    ready.countDown();
                    start.await(1, TimeUnit.SECONDS);
                    try {
                        bookingService.createBooking("AI101", "Passenger-" + passengerNumber, 1);
                        return true;
                    } catch (NoSeatsAvailableException exception) {
                        return false;
                    }
                }));
            }

            assertTrue(ready.await(1, TimeUnit.SECONDS));
            start.countDown();

            int successCount = 0;
            int rejectedCount = 0;
            for (Future<Boolean> future : futures) {
                if (future.get(1, TimeUnit.SECONDS)) {
                    successCount++;
                } else {
                    rejectedCount++;
                }
            }

            assertEquals(2, successCount);
            assertEquals(1, rejectedCount);
        } finally {
            executor.shutdownNow();
        }
    }
}
