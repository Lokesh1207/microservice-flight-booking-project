package com.fligh_booking_app.main_service.client;

import com.fligh_booking_app.main_service.dto.FlightResponse;
import com.fligh_booking_app.main_service.dto.SeatRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "flight-service", url = "${flight.service.base-url}", fallback = FlightServiceFallback.class)
public interface FlightServiceClient {

    @GetMapping("/api/internal/flights/search")
    List<FlightResponse> search(
            @RequestParam String source,
            @RequestParam String destination,
            @RequestParam String date);

    @PostMapping("/api/internal/flights/book")
    FlightResponse book(@RequestBody SeatRequest req);

    @PostMapping("/api/internal/flights/cancel")
    FlightResponse cancel(@RequestBody SeatRequest req);
}
