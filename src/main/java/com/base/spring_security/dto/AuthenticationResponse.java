package com.base.spring_security.dto;

import lombok.Builder;

@Builder
public record AuthenticationResponse(String jwt) {
}
