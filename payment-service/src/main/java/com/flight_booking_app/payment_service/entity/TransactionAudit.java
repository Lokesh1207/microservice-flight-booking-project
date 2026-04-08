package com.flight_booking_app.payment_service.entity;

import jakarta.persistence.Id;
import lombok.Data;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Document(collection = "transaction_audits")
@Data
public class TransactionAudit {

    @Id
    private String id;

    private String bookingId;
    private Long userId;
    private Long flightId;
    private BigDecimal amount;
    private String paymentMethod;
    private String transactionRef;

    // What happened — PAYMENT_INITIATED, PAYMENT_SUCCESS,
    //                 PAYMENT_FAILED, REFUND_INITIATED, REFUND_SUCCESS
    private String action;
    private String status;
    private String remarks;
    private LocalDateTime timestamp;
}
