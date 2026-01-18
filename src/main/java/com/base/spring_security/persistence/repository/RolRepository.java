package com.base.spring_security.persistence.repository;

import com.base.spring_security.persistence.entity.security.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RolRepository extends JpaRepository<Role,Long> {
    Optional<Role> findByName(String defaultRol);
}
