package com.flight_booking_app.payment_service.controller;


import com.flight_booking_app.payment_service.entity.TransactionAudit;
import com.flight_booking_app.payment_service.requestdto.PaymentRequestDto;
import com.flight_booking_app.payment_service.requestdto.RefundRequestDto;
import com.flight_booking_app.payment_service.responsedto.PaymentResponse;
import com.flight_booking_app.payment_service.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/process")
    public ResponseEntity<PaymentResponse> processPayment(@Valid @RequestBody PaymentRequestDto req) {
        return ResponseEntity.ok(paymentService.processPayment(req));
    }

    @PostMapping("/refund")
    public ResponseEntity<PaymentResponse> refund(@Valid @RequestBody RefundRequestDto req) {
        return ResponseEntity.ok(paymentService.processRefund(req));
    }

    @GetMapping("/status/{bookingId}")
    public ResponseEntity<PaymentResponse> getStatus(@PathVariable String bookingId) {
        return ResponseEntity.ok(paymentService.getPaymentStatus(bookingId));
    }

    @GetMapping("/audit/booking/{bookingId}")
    public ResponseEntity<List<TransactionAudit>> getAuditByBooking(@PathVariable String bookingId) {
        return ResponseEntity.ok(paymentService.getAuditTrail(bookingId));
    }

    @GetMapping("/audit/user/{userId}")
    public ResponseEntity<List<TransactionAudit>> getAuditByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(paymentService.getAuditByUser(userId));
    }
}