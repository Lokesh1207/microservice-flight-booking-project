package com.fligh_booking_app.main_service.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UserRequestDto {
    @NotBlank
    private String name;

    @NotBlank
    @Email
    private String email;
}
