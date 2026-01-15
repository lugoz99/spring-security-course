package com.base.spring_security.dto;


import lombok.Builder;

@Builder
public record RegisterUser(Long id,String userName,String name,String role, String jwt) {
}
