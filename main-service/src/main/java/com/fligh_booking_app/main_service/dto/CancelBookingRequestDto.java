package com.fligh_booking_app.main_service.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CancelBookingRequestDto {
    @NotBlank
    private String bookingId;
}
