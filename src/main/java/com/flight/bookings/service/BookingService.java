package com.flight.bookings.service;

import com.flight.bookings.dto.BookingRequest;
import com.flight.bookings.dto.BookingResponse;
import com.flight.bookings.exception.BusinessRuleException;
import com.flight.bookings.model.Booking;
import com.flight.bookings.model.SpecialDeal;
import com.flight.bookings.repository.BookingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BookingService {

    static final String DUPLICATE_BOOKING = "This phone number has already booked this deal.";

    private final BookingRepository bookingRepository;
    private final DealService dealService;

    @Transactional
    public BookingResponse createBooking(BookingRequest request) {
        SpecialDeal deal = dealService.findDeal(request.dealId());

        if (deal.isExpired()) {
            throw new BusinessRuleException("This deal has expired and can no longer be booked.");
        }
        if (bookingRepository.existsBySpecialDealIdAndPhone(deal.getId(), request.phone())) {
            throw new BusinessRuleException(DUPLICATE_BOOKING);
        }

        try {
            Booking booking = bookingRepository.saveAndFlush(
                    new Booking(request.passengerName().trim(), request.phone(), deal));
            return BookingResponse.from(booking);
        } catch (DataIntegrityViolationException e) {
            // Two identical requests raced past the check above; the unique constraint caught it.
            throw new BusinessRuleException(DUPLICATE_BOOKING);
        }
    }

    public List<BookingResponse> getAllBookings() {
        return bookingRepository.findAllByOrderByBookedAtDesc().stream()
                .map(BookingResponse::from)
                .toList();
    }
}
