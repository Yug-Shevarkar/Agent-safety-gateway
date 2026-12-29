package com.example.Agent_safety_gateway.config;

import jakarta.servlet.DispatcherType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain security(HttpSecurity http) throws Exception {
        return http
                // Basic auth API only. Turn CSRF back on when adding web forms on Day 8
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**",
                                "/actuator/health").permitAll()
                        .requestMatchers("/api/approvals/**").hasRole("MANAGER")
                        // Direct refunds skip the gateway, so only a manager may use them
                        .requestMatchers(HttpMethod.POST, "/api/refunds").hasRole("MANAGER")
                        .anyRequest().authenticated())
                .httpBasic(Customizer.withDefaults())
                .build();
    }

    // Default passwords are for your own computer only
    @Bean
    UserDetailsService users(
            @Value("${AGENT_PASSWORD:agent123}") String agentPassword,
            @Value("${MANAGER_PASSWORD:manager123}") String managerPassword) {
        return new InMemoryUserDetailsManager(
                User.withUsername("agent").password("{noop}" + agentPassword).roles("AGENT").build(),
                User.withUsername("manager").password("{noop}" + managerPassword).roles("MANAGER").build());
    }
}
