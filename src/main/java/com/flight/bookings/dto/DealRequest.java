package com.flight.bookings.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.Instant;

public record DealRequest(
        @NotBlank @Size(max = 100) String departureCity,
        @NotBlank @Size(max = 100) String arrivalCity,
        @NotNull @DecimalMin(value = "0.01", message = "must be greater than 0")
        @Digits(integer = 8, fraction = 2) BigDecimal cost,
        @NotNull @Future(message = "must be in the future") Instant expiresAt
) {

    @AssertTrue(message = "Departure and arrival cities must be different")
    public boolean isDifferentCities() {
        if (departureCity == null || arrivalCity == null) {
            return true; // handled by @NotBlank
        }
        return !departureCity.trim().equalsIgnoreCase(arrivalCity.trim());
    }
}
