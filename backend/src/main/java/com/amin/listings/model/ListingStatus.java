package com.amin.listings.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum ListingStatus {
    @JsonProperty("active") ACTIVE,     // maps the JSON text to the constant
    @JsonProperty("pending") PENDING,
    @JsonProperty("sold") SOLD
}