package com.flight.bookings.config;

import com.flight.bookings.model.SpecialDeal;
import com.flight.bookings.repository.SpecialDealRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

/**
 * Seeds sample deals on startup when there are no active deals, so a fresh install
 * (or a long-running demo whose deals have expired) always has something to show.
 * Disable with app.demo-data.enabled=false.
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnBooleanProperty(name = "app.demo-data.enabled", matchIfMissing = true)
public class DemoDataLoader implements ApplicationRunner {

    private final SpecialDealRepository dealRepository;

    @Override
    public void run(ApplicationArguments args) {
        Instant now = Instant.now();
        if (dealRepository.existsByExpiresAtAfter(now)) {
            return;
        }
        dealRepository.saveAll(List.of(
                new SpecialDeal("New York", "London", new BigDecimal("349.99"), now.plus(Duration.ofDays(7))),
                new SpecialDeal("London", "Paris", new BigDecimal("89.00"), now.plus(Duration.ofDays(3))),
                new SpecialDeal("Mumbai", "Dubai", new BigDecimal("179.50"), now.plus(Duration.ofDays(10))),
                new SpecialDeal("Tokyo", "Sydney", new BigDecimal("499.99"), now.plus(Duration.ofDays(14))),
                new SpecialDeal("Singapore", "Bangkok", new BigDecimal("129.00"), now.plus(Duration.ofDays(5)))
        ));
        log.info("Seeded demo deals");
    }
}
