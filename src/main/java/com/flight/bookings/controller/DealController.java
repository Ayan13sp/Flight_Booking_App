package com.flight.bookings.controller;

import com.flight.bookings.dto.DealResponse;
import com.flight.bookings.service.DealService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Public endpoint: deals customers can currently book. */
@RestController
@RequestMapping("/api/deals")
@RequiredArgsConstructor
public class DealController {

    private final DealService dealService;

    @GetMapping
    public List<DealResponse> getActiveDeals() {
        return dealService.getActiveDeals();
    }
}
