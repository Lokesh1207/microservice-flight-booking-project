package com.fligh_booking_app.main_service.client;

import com.fligh_booking_app.main_service.dto.PaymentRequestDto;
import com.fligh_booking_app.main_service.dto.PaymentResponse;
import com.fligh_booking_app.main_service.dto.RefundRequestDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
@Slf4j
public class PaymentServiceFallback implements PaymentServiceClient {

    @Override
    public PaymentResponse processPayment(PaymentRequestDto req) {
        log.error("Payment service unavailable — bookingId={}",
                req.getBookingId());
        throw new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Payment service unavailable. Please try again later.");
    }

    @Override
    public PaymentResponse refund(RefundRequestDto req) {
        log.error("Refund service unavailable — bookingId={}",
                req.getBookingId());
        throw new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Refund service unavailable. Please try again later.");
    }
}