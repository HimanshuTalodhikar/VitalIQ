package com.vitaliq.apigateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    @Bean
    public SecurityWebFilterChain springSecurityFilterChain(ServerHttpSecurity http) {
        http
            .csrf(ServerHttpSecurity.CsrfSpec::disable)
            .authorizeExchange(exchanges -> exchanges
                // Auth endpoints are permitted implicitly via gateway filters (if handled at service level)
                // But specifically for gateway security, we allow all and rely on our custom filter for specific paths.
                .pathMatchers("/api/v1/auth/**", "/eureka/**").permitAll()
                .anyExchange().permitAll()
            );
        return http.build();
    }
}
