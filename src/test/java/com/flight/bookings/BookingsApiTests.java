package com.flight.bookings;

import com.flight.bookings.model.Booking;
import com.flight.bookings.model.SpecialDeal;
import com.flight.bookings.repository.BookingRepository;
import com.flight.bookings.repository.SpecialDealRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "app.demo-data.enabled=false")
@AutoConfigureMockMvc
class BookingsApiTests {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private SpecialDealRepository dealRepository;

    @Autowired
    private BookingRepository bookingRepository;

    private SpecialDeal activeDeal;
    private SpecialDeal expiredDeal;

    @BeforeEach
    void setUp() {
        bookingRepository.deleteAll();
        dealRepository.deleteAll();
        Instant now = Instant.now();
        activeDeal = dealRepository.save(
                new SpecialDeal("London", "Paris", new BigDecimal("89.00"), now.plus(Duration.ofDays(1))));
        expiredDeal = dealRepository.save(
                new SpecialDeal("Rome", "Berlin", new BigDecimal("59.00"), now.minus(Duration.ofHours(1))));
    }

    // ---------- Public: deals ----------

    @Test
    void listsOnlyActiveDeals() throws Exception {
        mvc.perform(get("/api/deals"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].departureCity").value("London"))
                .andExpect(jsonPath("$[0].expired").value(false));
    }

    // ---------- Public: bookings ----------

    @Test
    void booksAnActiveDeal() throws Exception {
        mvc.perform(json(post("/api/bookings"), booking(activeDeal.getId(), "+447700900123")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.passengerName").value("Jane Doe"))
                .andExpect(jsonPath("$.departureCity").value("London"));
    }

    @Test
    void rejectsBookingForExpiredDeal() throws Exception {
        mvc.perform(json(post("/api/bookings"), booking(expiredDeal.getId(), "5551234567")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("This deal has expired and can no longer be booked."));
    }

    @Test
    void rejectsDuplicateBookingForSamePhone() throws Exception {
        String body = booking(activeDeal.getId(), "5551234567");
        mvc.perform(json(post("/api/bookings"), body)).andExpect(status().isCreated());
        mvc.perform(json(post("/api/bookings"), body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("This phone number has already booked this deal."));
    }

    @Test
    void rejectsBookingForUnknownDeal() throws Exception {
        mvc.perform(json(post("/api/bookings"), booking(999_999L, "5551234567")))
                .andExpect(status().isNotFound());
    }

    @Test
    void returnsFieldErrorsForInvalidBooking() throws Exception {
        String body = """
                {"dealId": %d, "passengerName": "", "phone": "abc"}
                """.formatted(activeDeal.getId());
        mvc.perform(json(post("/api/bookings"), body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.passengerName").exists())
                .andExpect(jsonPath("$.errors.phone").exists());
    }

    // ---------- Admin ----------

    @Test
    void adminEndpointsRequireAuthentication() throws Exception {
        mvc.perform(get("/api/admin/deals")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/admin/deals").with(httpBasic("admin", "wrong"))).andExpect(status().isUnauthorized());
    }

    @Test
    void adminSeesAllDealsIncludingExpired() throws Exception {
        mvc.perform(get("/api/admin/deals").with(admin()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void adminCreatesDeal() throws Exception {
        String body = """
                {"departureCity": "Delhi", "arrivalCity": "Goa", "cost": 49.99, "expiresAt": "%s"}
                """.formatted(Instant.now().plus(Duration.ofDays(2)));
        mvc.perform(json(post("/api/admin/deals"), body).with(admin()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.cost").value(49.99));
    }

    @Test
    void rejectsInvalidDeal() throws Exception {
        String body = """
                {"departureCity": "Delhi", "arrivalCity": "delhi", "cost": -5, "expiresAt": "%s"}
                """.formatted(Instant.now().minus(Duration.ofDays(1)));
        mvc.perform(json(post("/api/admin/deals"), body).with(admin()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.cost").exists())
                .andExpect(jsonPath("$.errors.expiresAt").exists())
                .andExpect(jsonPath("$.errors.differentCities").exists());
    }

    @Test
    void deletesDealWithoutBookings() throws Exception {
        mvc.perform(delete("/api/admin/deals/{id}", activeDeal.getId()).with(admin()))
                .andExpect(status().isNoContent());
        mvc.perform(delete("/api/admin/deals/{id}", activeDeal.getId()).with(admin()))
                .andExpect(status().isNotFound());
    }

    @Test
    void refusesToDeleteDealWithBookings() throws Exception {
        bookingRepository.save(new Booking("Jane Doe", "5551234567", activeDeal));
        mvc.perform(delete("/api/admin/deals/{id}", activeDeal.getId()).with(admin()))
                .andExpect(status().isConflict());
    }

    @Test
    void adminListsBookings() throws Exception {
        bookingRepository.save(new Booking("Jane Doe", "5551234567", activeDeal));
        mvc.perform(get("/api/admin/bookings").with(admin()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].arrivalCity").value("Paris"));
    }

    // ---------- helpers ----------

    private static MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder request, String body) {
        return request.contentType(MediaType.APPLICATION_JSON).content(body);
    }

    private static String booking(Long dealId, String phone) {
        return """
                {"dealId": %d, "passengerName": "Jane Doe", "phone": "%s"}
                """.formatted(dealId, phone);
    }

    private static org.springframework.test.web.servlet.request.RequestPostProcessor admin() {
        return httpBasic("admin", "admin123");
    }
}
