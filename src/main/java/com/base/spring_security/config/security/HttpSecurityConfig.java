package com.base.spring_security.config.security;


import com.base.spring_security.config.security.filter.JwtAuthenticationFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class HttpSecurityConfig{

    @Autowired
    private AuthenticationProvider daoProvider;

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public SecurityFilterChain resourceServerFilterChain(HttpSecurity http) throws Exception {
        return http.csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(
                        // sin estado
                        session->session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authenticationProvider(daoProvider)
                .addFilterBefore(jwtAuthenticationFilter,UsernamePasswordAuthenticationFilter.class)
                .authorizeHttpRequests( path -> {
                    path.requestMatchers(HttpMethod.POST,"/customers").permitAll();

                        path.requestMatchers(HttpMethod.POST,"/auth/authenticate").permitAll();
                        path.requestMatchers(HttpMethod.POST,"/auth/validate-token").permitAll();

                    //path.requestMatchers(HttpMethod.POST,"/auth/**").permitAll();
                    path.anyRequest().authenticated();
                }).build();


    }
}