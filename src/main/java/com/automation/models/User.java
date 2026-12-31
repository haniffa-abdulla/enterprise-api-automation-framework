package com.automation.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** A user. The nested records mirror the nested JSON objects, which appear only inside a user. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record User(
        Integer id,
        String name,
        String username,
        String email,
        Address address,
        String phone,
        String website,
        Company company) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Address(String street, String suite, String city, String zipcode, Geo geo) {
    }

    /** Coordinates, which the API returns as strings. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Geo(String lat, String lng) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Company(String name, String catchPhrase, String bs) {
    }
}
