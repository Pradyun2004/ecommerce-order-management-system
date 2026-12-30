package com.npc.ecommerce.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.npc.ecommerce.security.CustomUserDetailsService;
import com.npc.ecommerce.security.JwtAuthenticationFilter;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration config) throws Exception {

        return config.getAuthenticationManager();
    }

    @Bean
    public AuthenticationProvider authenticationProvider(
            CustomUserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder) {

        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider(userDetailsService);

        provider.setPasswordEncoder(passwordEncoder);

        return provider;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtAuthenticationFilter jwtAuthenticationFilter,
            AuthenticationProvider authenticationProvider)
            throws Exception {

        http
            .csrf(csrf -> csrf.disable())

            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS))

            .authorizeHttpRequests(auth -> auth
            	.requestMatchers("/", "/index.html", "/css/**",
                            "/js/**", "/images/**", "/favicon.ico").permitAll()
                .requestMatchers("/auth/register", "/auth/login")
                .permitAll()

                // Category and Product viewing
                .requestMatchers(HttpMethod.GET,
                        "/categories/**", "/products/**")
                .hasAnyRole("USER", "ADMIN")

                // Category and Product management
                .requestMatchers("/categories/**", "/products/**")
                .hasRole("ADMIN")

                // Disable old user CRUD APIs
                .requestMatchers("/users/**")
                .denyAll()

                // Cart management
                .requestMatchers("/cart/**")
                .hasRole("USER")

                // Admin order management
                .requestMatchers("/orders/all", "/orders/status/**")
                .hasRole("ADMIN")

                // Customer order management
                .requestMatchers("/orders/place/**",
                        "/orders/cancel/**", "/orders/user/**")
                .hasRole("USER")

                .requestMatchers(HttpMethod.GET, "/orders/**")
                .hasAnyRole("USER", "ADMIN")

                // Admin payment management
                .requestMatchers("/payments/all", "/payments/status/**")
                .hasRole("ADMIN")

                // Customer payment
                .requestMatchers("/payments/make/**")
                .hasRole("USER")

                .requestMatchers("/payments/order/**")
                .hasAnyRole("USER", "ADMIN")

                .anyRequest()
                .denyAll()
            )

            .exceptionHandling(exception -> exception
                .authenticationEntryPoint((request, response, e) ->
                    response.sendError(401, "Unauthorized")))

            .authenticationProvider(authenticationProvider)

            .addFilterBefore(
                jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}

/*
 * Method	 											Purpose
csrf.disable()							Planned stateless JWT API kosam CSRF disable chesthunnam
requestMatchers()						Login and registration endpoints select chesthundhi
permitAll()								Token lekunda access allow chesthundhi
anyRequest().authenticated()			Remaining endpoints ki authentication compulsory
http.build()							SecurityFilterChain create chesthundhi



- Manager: Authentication process ni coordinate chesthundhi.
- Provider: Actual username and password authentication chesthundhi.
*/
