package com.flight_booking_app.payment_service.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "payments")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "booking_id", nullable = false, unique = true)
    private String bookingId;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "flight_id", nullable = false)
    private Long flightId;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    // PENDING, SUCCESS, FAILED, REFUNDED
    @Column(nullable = false)
    private String status;

    // CREDIT_CARD, DEBIT_CARD, UPI, NET_BANKING
    @Column(name = "payment_method", nullable = false)
    private String paymentMethod;

    // Simulated transaction reference
    @Column(name = "transaction_ref", unique = true)
    private String transactionRef;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
