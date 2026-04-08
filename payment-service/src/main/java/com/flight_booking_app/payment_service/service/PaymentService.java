package com.flight_booking_app.payment_service.service;

import com.flight_booking_app.payment_service.entity.Payment;
import com.flight_booking_app.payment_service.entity.TransactionAudit;
import com.flight_booking_app.payment_service.repository.PaymentRepository;
import com.flight_booking_app.payment_service.repository.TransactionAuditRepository;
import com.flight_booking_app.payment_service.requestdto.PaymentRequestDto;
import com.flight_booking_app.payment_service.requestdto.RefundRequestDto;
import com.flight_booking_app.payment_service.responsedto.PaymentResponse;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final TransactionAuditRepository transactionAuditRepository;

    @Transactional
    public PaymentResponse processPayment(PaymentRequestDto paymentRequestDto) {
        log.info("Processing payment — bookingId={} amount={} method={}",
                paymentRequestDto.getBookingId(), paymentRequestDto.getAmount(), paymentRequestDto.getPaymentMethod());

        if (paymentRepository.findByBookingId(paymentRequestDto.getBookingId()).isPresent()) {
            log.warn("Duplicate payment attempt — bookingId={}", paymentRequestDto.getBookingId());
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Payment already exists for bookingId: " + paymentRequestDto.getBookingId());
        }

        saveAudit(paymentRequestDto.getBookingId(), paymentRequestDto.getUserId(), paymentRequestDto.getFlightId(), paymentRequestDto.getPaymentMethod(), paymentRequestDto.getAmount(), null, "PAYMENT_INITIATED", "PENDING", "Payment initiated");
        boolean paymentSuccess = simulatePaymentGateway(paymentRequestDto.getPaymentMethod());
        String transactionRef = "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        Payment payment = new Payment();
        payment.setBookingId(paymentRequestDto.getBookingId());
        payment.setUserId(paymentRequestDto.getUserId());
        payment.setFlightId(paymentRequestDto.getFlightId());
        payment.setAmount(paymentRequestDto.getAmount());
        payment.setTransactionRef(transactionRef);
        payment.setCreatedAt(LocalDateTime.now());
        payment.setUpdatedAt(LocalDateTime.now());
        payment.setPaymentMethod(paymentRequestDto.getPaymentMethod());

        if (paymentSuccess) {
            payment.setStatus("SUCCESS");
            Payment saved = paymentRepository.save(payment);
            saveAudit(paymentRequestDto.getBookingId(), paymentRequestDto.getUserId(), paymentRequestDto.getFlightId(), paymentRequestDto.getPaymentMethod(), paymentRequestDto.getAmount(), transactionRef, "PAYMENT_SUCCESS", "SUCCESS", "Payment completed");
            log.info("Payment success - bookingId = {} txnRef={}", paymentRequestDto.getBookingId(), transactionRef);
            return toResponseDto(saved);
        } else {
            payment.setStatus("FAILED");
            Payment saved = paymentRepository.save(payment);
            // Save audit — FAILED
            saveAudit(paymentRequestDto.getBookingId(), paymentRequestDto.getUserId(), paymentRequestDto.getFlightId(), paymentRequestDto.getPaymentMethod(), paymentRequestDto.getAmount(), transactionRef, "PAYMENT_FAILED", "FAILED", "Payment declined by gateway");

            log.error("Payment FAILED — bookingId={}", paymentRequestDto.getBookingId());
            throw new ResponseStatusException(HttpStatus.PAYMENT_REQUIRED, "Payment failed. Please try again.");
        }
    }

    private void saveAudit(String bookingId, Long userId, Long flightId, String paymentMethod, BigDecimal amount, String transactionRef, String action, String status, String remarks) {
        TransactionAudit audit = new TransactionAudit();
        audit.setBookingId(bookingId);
        audit.setUserId(userId);
        audit.setFlightId(flightId);
        audit.setAmount(amount);
        audit.setPaymentMethod(paymentMethod);
        audit.setTransactionRef(transactionRef);
        audit.setAction(action);
        audit.setStatus(status);
        audit.setRemarks(remarks);
        audit.setTimestamp(LocalDateTime.now());
        transactionAuditRepository.save(audit);
    }


    private boolean simulatePaymentGateway(String paymentMethod) {
        log.info("Calling payment Gateway - method={}", paymentMethod);
        return Math.random() > 0.2;
    }

    private PaymentResponse toResponseDto(Payment p) {
        return new PaymentResponse(
                p.getId(),
                p.getBookingId(),
                p.getTransactionRef(),
                p.getAmount(),
                p.getStatus(),
                p.getPaymentMethod(),
                p.getCreatedAt()
        );
    }

    @Transactional
    public PaymentResponse processRefund(RefundRequestDto refundRequestDto) {
        log.info("Processing refund — bookingId={}", refundRequestDto.getBookingId());
        Payment payment = paymentRepository.findByBookingId(refundRequestDto.getBookingId()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No payment found for bookingId: " + refundRequestDto.getBookingId()));
        if ("REFUNDED".equals(payment.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Refund already processed for bookingId: " + refundRequestDto.getBookingId());
        }

        if ("FAILED".equals(payment.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot refund a failed payment.");
        }
        saveAudit(payment.getBookingId(), payment.getUserId(), payment.getFlightId(), payment.getPaymentMethod(), payment.getAmount(), payment.getTransactionRef(), "REFUND_INITIATED", "PENDING", "Refund initiated on cancellation");

        payment.setStatus("REFUNDED");
        payment.setUpdatedAt(LocalDateTime.now());
        Payment saved = paymentRepository.save(payment);

        saveAudit(payment.getBookingId(), payment.getUserId(), payment.getFlightId(), payment.getPaymentMethod(), payment.getAmount(), payment.getTransactionRef(), "REFUND_SUCCESS", "REFUNDED", "Refund of " + payment.getAmount() + " processed successfully");

        log.info("Refund SUCCESS — bookingId={} amount={}", refundRequestDto.getBookingId(), payment.getAmount());
        return toResponseDto(saved);
    }

    public PaymentResponse getPaymentStatus(String bookingId) {
        Payment payment = paymentRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No payment found for bookingId: " + bookingId));
        return toResponseDto(payment);
    }

    public List<TransactionAudit> getAuditTrail(String bookingId) {
        return transactionAuditRepository.findByBookingId(bookingId);
    }

    public List<TransactionAudit> getAuditByUser(Long userId) {
        return transactionAuditRepository.findByUserId(userId);
    }
}