package soa.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;

    public SecurityConfig(JwtAuthFilter jwtAuthFilter) {
        this.jwtAuthFilter = jwtAuthFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
            .csrf(csrf -> csrf.disable())

            .sessionManagement(session ->
                session.sessionCreationPolicy(
                    SessionCreationPolicy.STATELESS))

            .authorizeHttpRequests(auth -> auth

                // Customers and agents can view properties
                .requestMatchers(
                    HttpMethod.GET,
                    "/properties/**"
                ).hasAnyAuthority(
                    "ROLE_CUSTOMER",
                    "ROLE_AGENT"
                )

                // Only agents can create properties
                .requestMatchers(
                    HttpMethod.POST,
                    "/properties"
                ).hasAuthority("ROLE_AGENT")

                // Only agents can update properties
                .requestMatchers(
                    HttpMethod.PUT,
                    "/properties/**"
                ).hasAuthority("ROLE_AGENT")

                // Only agents can delete properties
                .requestMatchers(
                    HttpMethod.DELETE,
                    "/properties/**"
                ).hasAuthority("ROLE_AGENT")

                .anyRequest().authenticated()
            )

            .addFilterBefore(
                jwtAuthFilter,
                UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }
}