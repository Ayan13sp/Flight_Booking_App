package com.flight.bookings.dto;

import com.flight.bookings.model.Booking;
import com.flight.bookings.model.SpecialDeal;

import java.math.BigDecimal;
import java.time.Instant;

public record BookingResponse(
        Long id,
        String passengerName,
        String phone,
        Instant bookedAt,
        Long dealId,
        String departureCity,
        String arrivalCity,
        BigDecimal cost
) {
    public static BookingResponse from(Booking booking) {
        SpecialDeal deal = booking.getSpecialDeal();
        return new BookingResponse(
                booking.getId(),
                booking.getPassengerName(),
                booking.getPhone(),
                booking.getBookedAt(),
                deal.getId(),
                deal.getDepartureCity(),
                deal.getArrivalCity(),
                deal.getCost()
        );
    }
}
