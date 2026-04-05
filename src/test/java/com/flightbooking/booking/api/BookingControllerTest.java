package com.flightbooking.booking.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class BookingControllerTest {

    @Autowired
    private MockMvc mockMvc;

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
}
