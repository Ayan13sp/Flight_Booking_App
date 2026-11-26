package com.flight.bookings.controller;

import com.flight.bookings.dto.BookingResponse;
import com.flight.bookings.dto.DealRequest;
import com.flight.bookings.dto.DealResponse;
import com.flight.bookings.service.BookingService;
import com.flight.bookings.service.DealService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Admin-only endpoints (secured with HTTP Basic, see SecurityConfig). */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final DealService dealService;
    private final BookingService bookingService;

    @GetMapping("/deals")
    public List<DealResponse> getAllDeals() {
        return dealService.getAllDeals();
    }

    @PostMapping("/deals")
    @ResponseStatus(HttpStatus.CREATED)
    public DealResponse createDeal(@Valid @RequestBody DealRequest request) {
        return dealService.createDeal(request);
    }

    @PutMapping("/deals/{id}")
    public DealResponse updateDeal(@PathVariable Long id, @Valid @RequestBody DealRequest request) {
        return dealService.updateDeal(id, request);
    }

    @DeleteMapping("/deals/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteDeal(@PathVariable Long id) {
        dealService.deleteDeal(id);
    }

    @GetMapping("/bookings")
    public List<BookingResponse> getAllBookings() {
        return bookingService.getAllBookings();
    }
}
