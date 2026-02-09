package com.squirrelcode.getnet.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record CarRequestDTO(
        @NotBlank(message = "Brand is required")
        String brand,

        @NotBlank(message = "Model is required")
        String model,

        @NotNull(message = "Year is required")
        @Positive(message = "Year must be positive")
        Integer year,

        @NotBlank(message = "Color is required")
        String color,

        @NotBlank(message = "License plate is required")
        String licensePlate,

        @NotNull(message = "Price is required")
        @Positive(message = "Price must be positive")
        BigDecimal price
) {
}
