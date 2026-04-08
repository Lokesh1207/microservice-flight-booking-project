package com.fligh_booking_app.main_service.controller;

import com.fligh_booking_app.main_service.dto.*;
import com.fligh_booking_app.main_service.service.FlightService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/flights")
@Tag(name = "Flight Operations", description = "Search flights, book and cancel bookings")
public class FlightController {

    @Autowired
    private FlightService flightService;

    @Operation(summary = "Search flights", description = "Checks Redis cache first, then calls flight-service")
    @GetMapping("/search")
    public ResponseEntity<List<FlightResponse>> search(
            @RequestParam String source,
            @RequestParam String destination,
            @RequestParam String date) {

        SearchRequest req = new SearchRequest();
        req.setSource(source);
        req.setDestination(destination);
        req.setDate(java.time.LocalDate.parse(date));
        return ResponseEntity.ok(flightService.search(req));
    }

    @Operation(summary = "Book a flight")
    @PostMapping("/book")
    public ResponseEntity<?> book(@Valid @RequestBody BookFlightRequestDto req) {
        try {
            return ResponseEntity.ok(flightService.book(req));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @Operation(summary = "Cancel booking")
    @PostMapping("/cancel")
    public ResponseEntity<?> cancel(@Valid @RequestBody CancelBookingRequestDto req) {
        try {
            return ResponseEntity.ok(flightService.cancel(req));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
