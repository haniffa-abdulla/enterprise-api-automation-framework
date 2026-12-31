package com.automation.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** The response to creating a booking: the generated id and the stored booking. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record CreatedBooking(Integer bookingid, Booking booking) {
}
