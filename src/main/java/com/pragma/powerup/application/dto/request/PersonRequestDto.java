package com.pragma.powerup.application.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record PersonRequestDto(
        @NotBlank String identificationNumber,
        @NotBlank String name,
        @NotBlank @Email String email) {
}
