package com.automation.models;

import com.fasterxml.jackson.annotation.JsonInclude;

/** Login details. Null fields are left out of the request body. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record AuthRequest(String username, String password) {

    /** Hides the values, because TestNG and assertion messages print objects with this method. */
    @Override
    public String toString() {
        return "AuthRequest[username=" + mask(username) + ", password=" + mask(password) + "]";
    }

    private static String mask(String value) {
        return value == null ? "<missing>" : "****";
    }
}
