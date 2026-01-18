package com.base.spring_security.service;

import com.base.spring_security.persistence.entity.security.Role;

import java.util.Optional;

public interface RoleService {
    Optional<Role> findDefaultRol();
}
