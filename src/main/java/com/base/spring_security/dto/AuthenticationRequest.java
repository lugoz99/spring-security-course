package com.base.spring_security.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

@Builder
public record AuthenticationRequest(
        @NotBlank
        @NotNull
        String userName,
        @NotBlank
        @NotNull
        String password
) {
}
