package com.fligh_booking_app.main_service.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fligh_booking_app.main_service.client.FlightServiceClient;
import com.fligh_booking_app.main_service.client.PaymentServiceClient;
import com.fligh_booking_app.main_service.dto.*;
import com.fligh_booking_app.main_service.entity.Booking;
import com.fligh_booking_app.main_service.repository.BookingRepository;
import com.fligh_booking_app.main_service.repository.UserRepository;
import io.github.resilience4j.retry.annotation.Retry;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;


@Service
@Slf4j
public class FlightService {

    @Autowired
    private FlightServiceClient flightServiceClient;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private UserRepository userRepository;

    @Value("${cache.flight-search.ttl-seconds}")
    private long cacheTTL;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private PaymentServiceClient paymentServiceClient;

    @Retry(name = "flightService", fallbackMethod = "searchFallback")
    public List<FlightResponse> search(SearchRequest searchRequest) {
        String cacheKey = searchRequest.getSource().toUpperCase() + ":" + searchRequest.getDestination().toUpperCase() + ":" + searchRequest.getDate();
        Object cachedData = redisTemplate.opsForValue().get(cacheKey);

        if (cachedData != null) {
            return objectMapper.convertValue(cachedData, List.class);
        }

        String source = searchRequest.getSource();
        String destination = searchRequest.getDestination();
        LocalDate date = searchRequest.getDate();

        List<FlightResponse> flightResponses = flightServiceClient.search(source, destination, String.valueOf(date));
        redisTemplate.opsForValue().set(cacheKey, flightResponses, Duration.ofSeconds(cacheTTL));
        return flightResponses;
    }

    @Transactional
    public Booking book(BookFlightRequestDto req) {
        userRepository.findById(req.getUserId()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found: " + req.getUserId()));

        log.info("Reserving seat — flightId={}", req.getFlightId());
        flightServiceClient.book(new SeatRequest(req.getFlightId()));
        Booking booking = new Booking();
        booking.setUserId(req.getUserId());
        booking.setFlightId(req.getFlightId());
        booking.setStatus("CONFIRMED");
        booking.setCreatedAt(LocalDateTime.now());
        booking.setUpdatedAt(LocalDateTime.now());
        Booking saved = bookingRepository.save(booking);

        log.info("Processing payment — bookingId={}", saved.getId());
        try {
            PaymentResponse paymentResponse = paymentServiceClient.processPayment(
                    new PaymentRequestDto(
                            saved.getId(),
                            req.getUserId(),
                            req.getFlightId(),
                            req.getAmount(),
                            req.getPaymentMethod()
                    ));

            saved.setStatus("CONFIRMED");
            saved.setUpdatedAt(LocalDateTime.now());
            Booking confirmed = bookingRepository.save(saved);

            log.info("Booking CONFIRMED — id={} txnRef={}", confirmed.getId(), paymentResponse.getTransactionRef());
            return confirmed;
        } catch (Exception e) {
            log.error("Payment failed — releasing seat. bookingId={}", saved.getId());
            flightServiceClient.cancel(new SeatRequest(req.getFlightId()));

            saved.setStatus("PAYMENT_FAILED");
            saved.setUpdatedAt(LocalDateTime.now());
            bookingRepository.save(saved);

            throw new ResponseStatusException(
                    HttpStatus.PAYMENT_REQUIRED,
                    "Payment failed. Seat released. Please try again.");
        }
    }

    @Transactional
    public Booking cancel(CancelBookingRequestDto req) {
        Booking booking = bookingRepository.findById(req.getBookingId()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found: " + req.getBookingId()));
        if ("CANCELLED".equals(booking.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Booking already cancelled");
        }
        log.info("Releasing seat — flightId={}", booking.getFlightId());
        flightServiceClient.cancel(new SeatRequest(booking.getFlightId()));
        log.info("Processing refund — bookingId={}", booking.getId());
        try {
            paymentServiceClient.refund(new RefundRequestDto(booking.getId()));
            log.info("Refund processed — bookingId={}", booking.getId());
        } catch (Exception e) {
            log.warn("Refund call failed — bookingId={} reason={}", booking.getId(), e.getMessage());
        }
        booking.setStatus("CANCELLED");
        booking.setUpdatedAt(LocalDateTime.now());
        Booking saved = bookingRepository.save(booking);
        log.info("Booking CANCELLED — id={}", saved.getId());
        return saved;
    }


    public List<FlightResponse> searchFallback(
            SearchRequest searchRequest, Exception ex) {
        log.error("ALL RETRIES EXHAUSTED — search failed: " + ex.getMessage());
        return List.of();
    }
}
