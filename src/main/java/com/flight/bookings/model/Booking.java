package com.flight.bookings.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(
        name = "bookings",
        // A phone number can book a given deal only once (also guards against double-click races)
        uniqueConstraints = @UniqueConstraint(name = "uk_booking_deal_phone", columnNames = {"special_deal_id", "phone"})
)
@Getter
@Setter
@NoArgsConstructor
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String passengerName;

    @Column(nullable = false, length = 16)
    private String phone;

    @Column(nullable = false)
    private Instant bookedAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "special_deal_id", nullable = false)
    private SpecialDeal specialDeal;

    public Booking(String passengerName, String phone, SpecialDeal specialDeal) {
        this.passengerName = passengerName;
        this.phone = phone;
        this.specialDeal = specialDeal;
        this.bookedAt = Instant.now();
    }
}
