package com.flight.bookings.service;

import com.flight.bookings.dto.DealRequest;
import com.flight.bookings.dto.DealResponse;
import com.flight.bookings.exception.BusinessRuleException;
import com.flight.bookings.exception.ResourceNotFoundException;
import com.flight.bookings.model.SpecialDeal;
import com.flight.bookings.repository.BookingRepository;
import com.flight.bookings.repository.SpecialDealRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DealService {

    private final SpecialDealRepository dealRepository;
    private final BookingRepository bookingRepository;
    private final ApplicationEventPublisher events;

    public List<DealResponse> getActiveDeals() {
        return dealRepository.findByExpiresAtAfterOrderByExpiresAtAsc(Instant.now()).stream()
                .map(DealResponse::from)
                .toList();
    }

    public List<DealResponse> getAllDeals() {
        return dealRepository.findAllByOrderByExpiresAtDesc().stream()
                .map(DealResponse::from)
                .toList();
    }

    @Transactional
    public DealResponse createDeal(DealRequest request) {
        SpecialDeal deal = new SpecialDeal();
        apply(request, deal);
        SpecialDeal saved = dealRepository.save(deal);
        events.publishEvent(new DealsChangedEvent());
        return DealResponse.from(saved);
    }

    @Transactional
    public DealResponse updateDeal(Long id, DealRequest request) {
        SpecialDeal deal = findDeal(id);
        apply(request, deal);
        events.publishEvent(new DealsChangedEvent());
        return DealResponse.from(deal);
    }

    @Transactional
    public void deleteDeal(Long id) {
        SpecialDeal deal = findDeal(id);
        if (bookingRepository.existsBySpecialDealId(id)) {
            throw new BusinessRuleException(
                    "This deal already has bookings and cannot be deleted. Change its expiry date to end it early.");
        }
        dealRepository.delete(deal);
        events.publishEvent(new DealsChangedEvent());
    }

    SpecialDeal findDeal(Long id) {
        return dealRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Deal " + id + " not found"));
    }

    private static void apply(DealRequest request, SpecialDeal deal) {
        deal.setDepartureCity(request.departureCity().trim());
        deal.setArrivalCity(request.arrivalCity().trim());
        deal.setCost(request.cost());
        deal.setExpiresAt(request.expiresAt());
    }
}
