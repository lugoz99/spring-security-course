package com.base.spring_security.service.implementation;

import com.base.spring_security.dto.SaveUser;
import com.base.spring_security.exception.InvalidPasswordException;
import com.base.spring_security.exception.ObjectNotFoundException;
import com.base.spring_security.persistence.entity.security.Role;
import com.base.spring_security.persistence.entity.security.User;
import com.base.spring_security.persistence.repository.UserRepository;
import com.base.spring_security.service.RoleService;
import com.base.spring_security.service.UserService;
import com.base.spring_security.util.RolEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Optional;


@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private RoleService roleService;

    @Override
    public User registerOneCustomer(SaveUser newUser) {

        validatePassword(newUser);

        User user = new User();
        user.setUsername(newUser.userName());
        user.setName(newUser.userName());
        Role defaultRole = roleService.findDefaultRol()
                .orElseThrow(()->new ObjectNotFoundException("Rol not found!"));
        user.setRole(defaultRole);
        user.setPassword(passwordEncoder.encode(newUser.password()));
        userRepository.save(user);
        return user;
    }

    @Override
    public Optional<User> findOneByUsername(String username) {
        return userRepository.findOneByUsername(username);
    }

    private void validatePassword(SaveUser newUser) {
        if(!StringUtils.hasText(newUser.password()) ||!StringUtils.hasText(newUser.repeatedPassword()) ){
            throw new InvalidPasswordException("Missed fields");
        }
        System.out.println(newUser.password()+"-"+ newUser.repeatedPassword());
        if(!newUser.password().equals(newUser.repeatedPassword())){
            throw new InvalidPasswordException("Password don't match");
        }
    }
}
