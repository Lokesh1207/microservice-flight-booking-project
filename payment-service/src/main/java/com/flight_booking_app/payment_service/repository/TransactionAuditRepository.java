package com.flight_booking_app.payment_service.repository;

import com.flight_booking_app.payment_service.entity.TransactionAudit;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionAuditRepository extends MongoRepository<TransactionAudit, String> {

    List<TransactionAudit> findByBookingId(String bookingId);

    List<TransactionAudit> findByUserId(Long userId);
}
