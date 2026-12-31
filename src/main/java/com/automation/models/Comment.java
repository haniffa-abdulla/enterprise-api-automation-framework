package com.automation.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** A comment on a post. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record Comment(Integer postId, Integer id, String name, String email, String body) {
}
