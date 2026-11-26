package com.flight.bookings.repository;

import com.flight.bookings.model.Booking;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    /** Fetches the deal in the same query to avoid N+1 selects when listing bookings. */
    @EntityGraph(attributePaths = "specialDeal")
    List<Booking> findAllByOrderByBookedAtDesc();

    boolean existsBySpecialDealIdAndPhone(Long dealId, String phone);

    boolean existsBySpecialDealId(Long dealId);
}
