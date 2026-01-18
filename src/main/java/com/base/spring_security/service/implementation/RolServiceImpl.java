package com.base.spring_security.service.implementation;


import com.base.spring_security.persistence.entity.security.Role;
import com.base.spring_security.persistence.repository.RolRepository;
import com.base.spring_security.service.RoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class RolServiceImpl implements RoleService {

    @Value("${security.default.role}")
    private String defaultRol;

    @Autowired
    private RolRepository rolRepository;
    @Override
    public Optional<Role> findDefaultRol() {
        return rolRepository.findByName(defaultRol);
    }
}
