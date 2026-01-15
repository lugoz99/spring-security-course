package com.base.spring_security.config.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class SecurityBeanInjector {

    /* Este campo guarda la referencia a tu UserDetailsService,
       que es el servicio que devuelve los datos de los usuarios
       (usuario, contraseña, roles) para la autenticación. */

    private final UserDetailsService userDetailsService;

    /* Constructor de la clase donde se inyecta el UserDetailsService.
       Esto asegura que el DaoAuthenticationProvider siempre tenga un UserDetailsService válido. */
    // Spring inyectará CustomUserDetailsService aquí
    public SecurityBeanInjector(UserDetailsService userDetailsService) {
        this.userDetailsService = userDetailsService;
    }

    /* Bean para AuthenticationManager.
       AuthenticationManager es el componente principal que gestiona la autenticación
       y delega en los AuthenticationProvider registrados (como nuestro DaoAuthenticationProvider). */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        /* Obtenemos el AuthenticationManager desde la configuración de Spring Security */
        return config.getAuthenticationManager();
    }

    /* Bean para PasswordEncoder.
       PasswordEncoder se utiliza para encriptar y comparar contraseñas.
       BCryptPasswordEncoder es recomendado por su seguridad. */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /* Bean para AuthenticationProvider (DaoAuthenticationProvider).
       Este provider se encarga de autenticar usuarios usando el UserDetailsService y el PasswordEncoder. */
    @Bean
    public AuthenticationProvider authenticationProvider() {
        /* Se crea el DaoAuthenticationProvider pasando el UserDetailsService */
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider(userDetailsService);

        /* Se asigna el PasswordEncoder para poder verificar las contraseñas correctamente */
        authProvider.setPasswordEncoder(passwordEncoder());

        /* Se devuelve el provider para que Spring Security lo use en la autenticación */
        return authProvider;
    }
}
