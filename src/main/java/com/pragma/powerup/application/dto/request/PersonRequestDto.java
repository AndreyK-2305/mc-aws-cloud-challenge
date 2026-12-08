package com.pragma.powerup.application.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PersonRequestDto(
        @NotBlank @Size(max = 50) String identificationNumber,
        @NotBlank @Size(max = 150) String name,
        @NotBlank @Email @Size(max = 254) String email) {
}
