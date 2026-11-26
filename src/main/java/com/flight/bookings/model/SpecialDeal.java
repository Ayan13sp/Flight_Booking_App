package com.flight.bookings.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "special_deals")
@Getter
@Setter
@NoArgsConstructor
public class SpecialDeal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String departureCity;

    @Column(nullable = false, length = 100)
    private String arrivalCity;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal cost;

    /** Stored as UTC so expiry is independent of server and browser time zones. */
    @Column(nullable = false)
    private Instant expiresAt;

    public SpecialDeal(String departureCity, String arrivalCity, BigDecimal cost, Instant expiresAt) {
        this.departureCity = departureCity;
        this.arrivalCity = arrivalCity;
        this.cost = cost;
        this.expiresAt = expiresAt;
    }

    public boolean isExpired() {
        return !expiresAt.isAfter(Instant.now());
    }
}
