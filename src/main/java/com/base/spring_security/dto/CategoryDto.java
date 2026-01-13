package com.base.spring_security.dto;

import jakarta.validation.constraints.NotBlank;

public record CategoryDto(@NotBlank String name) {
}
