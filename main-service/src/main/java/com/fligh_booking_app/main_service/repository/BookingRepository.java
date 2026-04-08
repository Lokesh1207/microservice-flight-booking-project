package com.fligh_booking_app.main_service.repository;

import com.fligh_booking_app.main_service.entity.Booking;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BookingRepository extends MongoRepository<Booking, String> {
}
