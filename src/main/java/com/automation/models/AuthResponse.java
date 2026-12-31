package com.automation.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** Login result: a token when the login succeeds, or a reason when it fails. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record AuthResponse(String token, String reason) {

    /** Hides the token, because assertion messages print objects with this method. */
    @Override
    public String toString() {
        return "AuthResponse[token=" + (token == null ? "<missing>" : "****") + ", reason=" + reason + "]";
    }
}
