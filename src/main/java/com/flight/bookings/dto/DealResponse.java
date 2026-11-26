package com.flight.bookings.dto;

import com.flight.bookings.model.SpecialDeal;

import java.math.BigDecimal;
import java.time.Instant;

public record DealResponse(
        Long id,
        String departureCity,
        String arrivalCity,
        BigDecimal cost,
        Instant expiresAt,
        boolean expired
) {
    public static DealResponse from(SpecialDeal deal) {
        return new DealResponse(
                deal.getId(),
                deal.getDepartureCity(),
                deal.getArrivalCity(),
                deal.getCost(),
                deal.getExpiresAt(),
                deal.isExpired()
        );
    }
}
