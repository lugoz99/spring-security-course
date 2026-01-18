package com.base.spring_security.service;

import com.base.spring_security.dto.SaveUser;
import com.base.spring_security.persistence.entity.security.User;

import java.util.Optional;

public interface UserService {
    User registerOneCustomer(SaveUser newUser);

    Optional<User> findOneByUsername(String userName);
}
