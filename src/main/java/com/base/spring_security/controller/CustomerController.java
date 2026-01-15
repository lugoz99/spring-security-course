package com.base.spring_security.controller;


import com.base.spring_security.dto.RegisterUser;
import com.base.spring_security.dto.SaveUser;
import com.base.spring_security.service.auth.AuthenticationService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@AllArgsConstructor
@RequestMapping("/customers")
public class CustomerController {

    private final AuthenticationService authenticationService;

    @PostMapping
    public ResponseEntity<RegisterUser>registerOne(@RequestBody @Valid SaveUser newUser){
        RegisterUser registerUser = authenticationService.registerOneCustomer(newUser);
        System.out.println(newUser.userName());
        System.out.println(newUser.password());
        return ResponseEntity.status(HttpStatus.CREATED).body(registerUser);
    }
}
