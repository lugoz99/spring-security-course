package com.base.spring_security.config.security;


import com.base.spring_security.config.handler.CustomAuthenticationHandler;
import com.base.spring_security.config.handler.CustomerAccessDeniedHandler;
import com.base.spring_security.config.security.filter.JwtAuthenticationFilter;
import com.base.spring_security.util.RolEnum;
import com.base.spring_security.util.RolePermissionEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class HttpSecurityConfig{

    @Autowired
    private AuthenticationProvider daoProvider;

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;
    @Autowired
    CustomAuthenticationHandler customAuthenticationHandler;

    @Autowired
    CustomerAccessDeniedHandler customerAccessDeniedHandler;

    @Autowired
    private AuthorizationManager<RequestAuthorizationContext> authorizationManager;
    @Bean
    public SecurityFilterChain resourceServerFilterChain(HttpSecurity http) throws Exception {
        return http.csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(
                        // Configura manejo de sesiones como STATELESS (sin sesiones HTTP)
                        session->session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authenticationProvider(daoProvider)
                .addFilterBefore(jwtAuthenticationFilter,UsernamePasswordAuthenticationFilter.class)
                .authorizeHttpRequests(authConfig->{
                    authConfig.anyRequest().access(authorizationManager);
                })
                .exceptionHandling(ex ->{
                    ex.authenticationEntryPoint(customAuthenticationHandler);
                    ex.accessDeniedHandler(customerAccessDeniedHandler);
                })
                .build();


    }


    private static void requestSecureMethodsA(AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry path) {

        //AUTENTICACIONES - ENDPOINTS  - PUBLICAS
        path.requestMatchers(HttpMethod.POST,"/customers").permitAll();
        path.requestMatchers(HttpMethod.POST,"/auth/authenticate").permitAll();
        path.requestMatchers(HttpMethod.POST,"/auth/validate-token").permitAll();

        //path.requestMatchers(HttpMethod.POST,"/auth/**").permitAll();
        path.anyRequest().authenticated();

    }

    private static void requestRolesAuthMatchers(AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry path) {
    /*
        Autorización endpoint de productos
     */

        path.requestMatchers(HttpMethod.GET,"/products")
                        .hasAnyRole(RolEnum.ADMINISTRATOR.name(), RolEnum.ASSISTANT_ADMINISTRATOR.name());
        path.requestMatchers(HttpMethod.GET,"/products")
                .hasAnyRole(RolEnum.ADMINISTRATOR.name(), RolEnum.ASSISTANT_ADMINISTRATOR.name());

        path.requestMatchers(HttpMethod.PUT,"/categories/{categoryId}/disabled")
                .hasRole(RolEnum.ADMINISTRATOR.name());

    }

    private static void requestPermissionMatchers(AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry path) {
    /*
        Autorización endpoint de productos ROLE_
     */

        path.requestMatchers(HttpMethod.GET,"/products")
                .hasAuthority(RolePermissionEnum.READ_ALL_PRODUCTS.name());
        path.requestMatchers(HttpMethod.GET,"/products/{id}")
                .hasAuthority(RolePermissionEnum.READ_ONE_PRODUCT.name());
        path.requestMatchers(HttpMethod.POST,"/products/{id}")
                .hasAuthority(RolePermissionEnum.CREATE_PRODUCT.name());

                         /*
                            Autorización endpoint de categorias
                         */
        path.requestMatchers(HttpMethod.POST,"/customers").permitAll();
        path.requestMatchers(HttpMethod.POST,"/auth/authenticate").permitAll();
        path.requestMatchers(HttpMethod.POST,"/auth/validate-token").permitAll();

        //path.requestMatchers(HttpMethod.POST,"/auth/**").permitAll();
        path.anyRequest().authenticated();
    }
}