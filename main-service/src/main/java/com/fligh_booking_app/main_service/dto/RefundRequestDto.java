package com.fligh_booking_app.main_service.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class RefundRequestDto {

    @NotBlank
    private String bookingId;
}
