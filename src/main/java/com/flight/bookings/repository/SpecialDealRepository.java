package com.flight.bookings.repository;

import com.flight.bookings.model.SpecialDeal;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;

public interface SpecialDealRepository extends JpaRepository<SpecialDeal, Long> {

    List<SpecialDeal> findByExpiresAtAfterOrderByExpiresAtAsc(Instant now);

    boolean existsByExpiresAtAfter(Instant now);

    List<SpecialDeal> findAllByOrderByExpiresAtDesc();
}
