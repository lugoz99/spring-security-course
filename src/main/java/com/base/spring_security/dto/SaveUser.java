package com.base.spring_security.dto;

import jakarta.validation.constraints.Size;
import lombok.Builder;

@Builder
public record SaveUser(
        String userName,
        @Size(min = 4)
        String name,
        @Size(min = 8)
        String password,
        @Size(min = 8)
        String repeatedPassword
) {
}
