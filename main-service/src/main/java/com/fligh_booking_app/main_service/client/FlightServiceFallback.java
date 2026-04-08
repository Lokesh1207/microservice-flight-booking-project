package com.fligh_booking_app.main_service.client;

import com.fligh_booking_app.main_service.dto.FlightResponse;
import com.fligh_booking_app.main_service.dto.SeatRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
@Slf4j
public class FlightServiceFallback implements FlightServiceClient {
    @Override
    public List<FlightResponse> search(String source, String destination, String date) {
        log.error("🚨 Flight search failed (Fallback triggered). Source: {}, Destination: {}", source, destination);
        return Collections.emptyList();
    }

    @Override
    public FlightResponse book(SeatRequest req) {
        log.error("🚨 Flight booking failed (Fallback triggered). Request: {}", req);
        throw new RuntimeException("Flight booking service is unavailable. Please try again later.");
    }

    @Override
    public FlightResponse cancel(SeatRequest req) {
        log.error("🚨 Flight cancel failed (Fallback triggered). Request: {}", req);
        throw new RuntimeException("Flight cancel service is unavailable. Please try again later.");
    }
}
