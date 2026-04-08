package com.fligh_booking_app.flight_service.service;

import com.fligh_booking_app.flight_service.dto.FlightResponse;
import com.fligh_booking_app.flight_service.dto.SearchRequest;
import com.fligh_booking_app.flight_service.entity.Flight;
import com.fligh_booking_app.flight_service.repository.FlightRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class FlightService {

    @Autowired
    private FlightRepository flightRepository;

    public List<FlightResponse> search(SearchRequest searchRequest) {
        return flightRepository
                .findByOriginAndDestinationAndDepartureDate(
                        searchRequest.getSource().toUpperCase(),
                        searchRequest.getDestination().toUpperCase(),
                        searchRequest.getDate())
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public FlightResponse book(Long flightId) {
        Flight flight = flightRepository.findById(flightId).orElseThrow(() -> new RuntimeException("Flight not found: " + flightId));
        if (flight.getAvailableSeats() <= 0) {
            throw new RuntimeException("No seats available");
        }
        flight.setAvailableSeats(flight.getAvailableSeats() - 1);
        return toResponse(flightRepository.save(flight));
    }

    @Transactional
    public FlightResponse cancel(Long flightId) {
        Flight flight = flightRepository.findById(flightId).orElseThrow(() -> new RuntimeException("Flight not found: " + flightId));
        flight.setAvailableSeats(flight.getAvailableSeats() + 1);
        return toResponse(flightRepository.save(flight));
    }

    private FlightResponse toResponse(Flight flight) {
        FlightResponse response = new FlightResponse();
        response.setId(flight.getId());
        response.setFlightNumber(flight.getFlightNumber());
        response.setOrigin(flight.getOrigin());
        response.setDestination(flight.getDestination());
        response.setDepartureDate(flight.getDepartureDate());
        response.setDepartureTime(flight.getDepartureTime());
        response.setAvailableSeats(flight.getAvailableSeats());
        response.setPrice(flight.getPrice());
        return response;
    }
}
