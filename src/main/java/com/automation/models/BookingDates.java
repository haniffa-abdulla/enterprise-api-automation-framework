package com.automation.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** Stay dates in {@code yyyy-MM-dd} format, kept as the text the API sends. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record BookingDates(String checkin, String checkout) {
}
