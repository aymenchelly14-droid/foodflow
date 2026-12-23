package com.foodflow.backend.config;

import com.foodflow.backend.security.JwtAuthenticationFilter;
import com.foodflow.backend.security.JwtService;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private static final Logger journal = LoggerFactory.getLogger(SecurityConfig.class);

    private final JwtService jwtService;
    private final String origineAutorisee;

    public SecurityConfig(JwtService jwtService,
                          @Value("${foodflow.cors.origine}") String origineAutorisee) {
        this.jwtService = jwtService;
        this.origineAutorisee = origineAutorisee;
    }

    /** Hachage BCrypt des mots de passe (NF-04). */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .cors(Customizer.withDefaults())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/**").permitAll()
                        // Photos des plats : lecture publique, car une balise <img> n'envoie pas de jeton
                        .requestMatchers("/images/**").permitAll()
                        .requestMatchers("/api/catalogue/**").hasAnyRole("CLIENT", "GERANT")
                        .requestMatchers("/api/gerant/**").hasRole("GERANT")
                        .requestMatchers("/api/commandes/**").hasAnyRole("CLIENT", "GERANT")
                        .anyRequest().authenticated())
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))
                        .accessDeniedHandler((requete, reponse, exception) -> {
                            // BF-12 : toute tentative d'accès non autorisé est enregistrée
                            journal.warn("Accès refusé : {} {}", requete.getMethod(), requete.getRequestURI());
                            reponse.sendError(HttpServletResponse.SC_FORBIDDEN);
                        }))
                .addFilterBefore(new JwtAuthenticationFilter(jwtService),
                        UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    /** Autorise uniquement l'origine du front-end React. */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of(origineAutorisee));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("Authorization", "Content-Type"));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", configuration);
        return source;
    }
}
