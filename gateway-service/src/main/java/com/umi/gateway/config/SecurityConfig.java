package com.umi.gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;

import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        http
            .csrf(ServerHttpSecurity.CsrfSpec::disable) // Disable CSRF
            .authorizeExchange(exchange -> exchange
                .anyExchange().permitAll() // Permit all requests, auth is handled by our custom filter
            )
            .formLogin(ServerHttpSecurity.FormLoginSpec::disable) // Disable form login
            .httpBasic(ServerHttpSecurity.HttpBasicSpec::disable); // Disable http basic

        return http.build();
    }
}
