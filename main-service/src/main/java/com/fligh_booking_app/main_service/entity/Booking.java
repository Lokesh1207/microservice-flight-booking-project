package com.fligh_booking_app.main_service.entity;

import jakarta.persistence.Id;
import lombok.Data;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "bookings")
@Data
public class Booking {
    @Id
    private String id;
    private Long userId;
    private Long flightId;
    private String status; // CONFIRMED or CANCELLED
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
