package com.procureflow.config;

import com.procureflow.security.JwtAuthFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import java.util.List;

@Configuration
public class SecurityConfig {
    @Bean PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http, JwtAuthFilter jwtFilter) throws Exception {
        return http.csrf(c -> c.disable())
            .cors(Customizer.withDefaults())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(a -> a
                .requestMatchers("/api/auth/**", "/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/vendors/**").hasAnyRole("ADMIN", "PROCUREMENT")
                .requestMatchers(HttpMethod.PUT, "/api/vendors/**").hasAnyRole("ADMIN", "PROCUREMENT")
                .requestMatchers(HttpMethod.DELETE, "/api/vendors/**").hasAnyRole("ADMIN", "PROCUREMENT")
                .requestMatchers(HttpMethod.POST, "/api/budgets").hasAnyRole("ADMIN", "FINANCE")
                .requestMatchers(HttpMethod.POST, "/api/requests/*/quotes").hasAnyRole("ADMIN", "PROCUREMENT")
                .requestMatchers("/api/purchase-orders/**").hasAnyRole("ADMIN", "PROCUREMENT", "FINANCE")
                .requestMatchers("/api/audit-logs").hasAnyRole("ADMIN", "FINANCE")
                .requestMatchers(HttpMethod.PATCH, "/api/requests/*/decision").hasAnyRole("ADMIN", "MANAGER", "FINANCE", "PROCUREMENT")
                .anyRequest().authenticated())
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class).build();
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration c = new CorsConfiguration();
        c.setAllowedOrigins(List.of("http://localhost:5173"));
        c.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));
        c.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        c.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource s = new UrlBasedCorsConfigurationSource();
        s.registerCorsConfiguration("/**", c);
        return s;
    }
}
