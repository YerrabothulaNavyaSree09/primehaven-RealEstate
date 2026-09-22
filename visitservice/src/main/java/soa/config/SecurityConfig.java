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

                // Customers and agents can view visits
                .requestMatchers(
                    HttpMethod.GET,
                    "/visits/**"
                ).hasAnyAuthority(
                    "ROLE_CUSTOMER",
                    "ROLE_AGENT"
                )

                // Customers can schedule visits
                .requestMatchers(
                    HttpMethod.POST,
                    "/visits"
                ).hasAuthority("ROLE_CUSTOMER")

                // Customers can cancel visits
                .requestMatchers(
                    HttpMethod.PUT,
                    "/visits/*/cancel"
                ).hasAuthority("ROLE_CUSTOMER")

                // Agents can update visits
                .requestMatchers(
                    HttpMethod.PUT,
                    "/visits/**"
                ).hasAuthority("ROLE_AGENT")

                // Agents can delete visits
                .requestMatchers(
                    HttpMethod.DELETE,
                    "/visits/**"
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