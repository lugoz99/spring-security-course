package com.base.spring_security.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record ProductDto(
        @NotBlank
        String name,
        @NotNull(message = "El precio es obligatorio")
        @Positive(message = "El precio debe ser positivo")
        @DecimalMin(value = "0.01")
        BigDecimal price,
        Long categoryId
) { }
