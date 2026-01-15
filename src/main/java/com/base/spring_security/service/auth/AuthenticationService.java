package com.base.spring_security.service.auth;


import com.base.spring_security.dto.AuthenticationRequest;
import com.base.spring_security.dto.AuthenticationResponse;
import com.base.spring_security.dto.RegisterUser;
import com.base.spring_security.dto.SaveUser;
import com.base.spring_security.exception.ObjectNotFoundException;
import com.base.spring_security.persistence.entity.User;
import com.base.spring_security.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@Service
public class AuthenticationService {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtService jwtService;


    @Autowired
    private AuthenticationManager authenticationManager;

    public RegisterUser registerOneCustomer(SaveUser newUser){
        User user = userService.registerOneCustomer(newUser);
        String jwt = jwtService.generateJwt(user,generateExtraClaims(user));
        return new RegisterUser(
                user.getId(),
                user.getName(),
                user.getUsername(),
                user.getRole().name(),
                jwt
                );
    }

    public Map<String,Object> generateExtraClaims(User user){
        HashMap<String,Object> extraClaims = new HashMap<>();
        extraClaims.put("name",user.getName());
        extraClaims.put("role",user.getRole().name());
        extraClaims.put("authorities",user.getAuthorities());
        return extraClaims;
    }

    /// Auténtica un usuario y genera un JWT si las credenciales son válidas.
    ///
    /// @param request Credenciales del usuario (username y password)
    /// @return AuthenticationResponse conteniendo el JWT generado
    public AuthenticationResponse login(AuthenticationRequest request) {

        // Delega la autenticación a Spring Security, que valida:
        // - Usuario existe en la base de datos
        // - Contraseña coincide (BCrypt)
        // - Estado de la cuenta (enabled, accountNonLocked, accountNonExpired)
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.userName(),
                        request.password()
                )
        );

        // Extrae el usuario del objeto Authentication retornado
        // Pattern matching para verificar tipo y hacer casting de forma segura
        if (!(authentication.getPrincipal() instanceof User user)) {
            throw new IllegalStateException("Authenticated principal is not User");
        }

        // Genera el JWT incluyendo claims personalizados del usuario
        String jwt = jwtService.generateJwt(user, generateExtraClaims(user));
        System.out.println(jwt);
        // Retorna el token al cliente para uso en requests subsiguientes
        return AuthenticationResponse.builder()
                .jwt(jwt)
                .build();
    }


    public boolean validateToken(String token) {

        String username = jwtService.extractUsername(token);

        return userService.findOneByUsername(username)
                .map(user -> jwtService.isTokenValid(token, user))  /* si existe, valida */
                .orElse(false);                                     /* si no existe, token inválido */
    }


    public User findLoggedInUser(){
        UsernamePasswordAuthenticationToken auth =(UsernamePasswordAuthenticationToken)
                SecurityContextHolder.getContext().getAuthentication();
        String username =(String) Objects.requireNonNull(auth).getPrincipal();
        return userService.findOneByUsername(username)
                    .orElseThrow(()->new ObjectNotFoundException("Not found!"));

    }

}
