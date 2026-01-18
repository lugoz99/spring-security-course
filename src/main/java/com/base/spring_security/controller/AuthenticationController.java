package com.base.spring_security.controller;


import com.base.spring_security.dto.AuthenticationRequest;
import com.base.spring_security.dto.AuthenticationResponse;
import com.base.spring_security.persistence.entity.security.User;
import com.base.spring_security.service.auth.AuthenticationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthenticationController {

    @Autowired
    private AuthenticationService authenticationService;
    @PostMapping("/authenticate")
    public ResponseEntity<AuthenticationResponse>authenticate(@RequestBody @Valid AuthenticationRequest request){
        AuthenticationResponse authenticationResponse = authenticationService.login(request);
        return ResponseEntity.ok(authenticationResponse);
    }

    /* Endpoint que valida si un JWT es válido o no */
    @GetMapping("/validate-token")
    public ResponseEntity<Boolean> validate(@RequestHeader("Authorization") String header) {

        /* Se elimina el prefijo "Bearer" del header */
        String token = header.substring(7);

        /* Se delega la validación al AuthenticationService */
        boolean valid = authenticationService.validateToken(token);

        return ResponseEntity.ok(valid);
    }

    @GetMapping("/profile")
    public ResponseEntity<User>getMyProfile(){
        User user = authenticationService.findLoggedInUser();
        return ResponseEntity.ok(user);
    }
}
