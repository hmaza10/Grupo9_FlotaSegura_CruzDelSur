package com.flotasegura.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import java.util.List;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http.csrf(csrf -> csrf.disable())
                .cors(Customizer.withDefaults())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/api/auth/login").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/lecturas").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/atenciones/escaladas/**", "/api/atenciones/escaladas")
                        .hasRole("SUPERVISOR")
                        .requestMatchers("/api/usuarios/**", "/api/roles/**").hasRole("ADMINISTRADOR")
                        .requestMatchers(HttpMethod.GET, "/api/buses/**", "/api/conductores/**", "/api/lecturas/**",
                                "/api/alertas/**", "/api/atenciones/**").authenticated()
                        .requestMatchers(HttpMethod.POST, "/api/buses/**", "/api/conductores/**").hasRole("ADMINISTRADOR")
                        .requestMatchers(HttpMethod.PUT, "/api/buses/**", "/api/conductores/**").hasRole("ADMINISTRADOR")
                        .requestMatchers(HttpMethod.PATCH, "/api/buses/**", "/api/conductores/**").hasRole("ADMINISTRADOR")
                        .requestMatchers(HttpMethod.DELETE, "/api/buses/**", "/api/conductores/**").hasRole("ADMINISTRADOR")
                        .requestMatchers(HttpMethod.POST, "/api/atenciones").hasRole("OPERADOR")
                        .requestMatchers(HttpMethod.PATCH, "/api/atenciones/*/resolucion").hasRole("SUPERVISOR")
                        .requestMatchers(HttpMethod.PATCH, "/api/atenciones/**").hasRole("OPERADOR")
                        .requestMatchers(HttpMethod.PATCH, "/api/alertas/**").hasAnyRole("OPERADOR")
                        .anyRequest().authenticated()).httpBasic(Customizer.withDefaults()).build();
    }

    @Bean
    public CorsFilter corsFilter() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowCredentials(true);
        config.setAllowedOrigins(List.of("http://localhost:4200"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return new CorsFilter(source);
    }
}
