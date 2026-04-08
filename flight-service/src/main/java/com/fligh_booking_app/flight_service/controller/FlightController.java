package com.fligh_booking_app.flight_service.controller;

import com.fligh_booking_app.flight_service.dto.FlightResponse;
import com.fligh_booking_app.flight_service.dto.SearchRequest;
import com.fligh_booking_app.flight_service.dto.SeatRequest;
import com.fligh_booking_app.flight_service.service.FlightService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/internal/flights")
public class FlightController {

    @Autowired
    private FlightService flightService;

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

    @PostMapping("/book")
    public ResponseEntity<?> book(@RequestBody SeatRequest req) {
        try {
            return ResponseEntity.ok(flightService.book(req.getFlightId()));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/cancel")
    public ResponseEntity<?> cancel(@RequestBody SeatRequest req) {
        try {
            return ResponseEntity.ok(flightService.cancel(req.getFlightId()));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
