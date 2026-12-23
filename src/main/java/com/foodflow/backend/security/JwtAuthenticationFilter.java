package com.foodflow.backend.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Lit le jeton « Bearer » de l'en-tête Authorization, puis place l'utilisateur
 * et son rôle dans le contexte de sécurité. Ce filtre n'est pas un bean :
 * il est ajouté à la chaîne de sécurité dans SecurityConfig.
 */
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String PREFIXE = "Bearer ";

    private final JwtService jwtService;

    public JwtAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String enTete = request.getHeader(HttpHeaders.AUTHORIZATION);

        if (enTete != null && enTete.startsWith(PREFIXE)) {
            String token = enTete.substring(PREFIXE.length());
            try {
                Claims claims = jwtService.extraireClaims(token);
                String role = claims.get("role", String.class);
                if (role != null) {
                    UsernamePasswordAuthenticationToken authentification =
                            new UsernamePasswordAuthenticationToken(
                                    claims.getSubject(),
                                    null,
                                    List.of(new SimpleGrantedAuthority("ROLE_" + role)));
                    SecurityContextHolder.getContext().setAuthentication(authentification);
                }
            } catch (JwtException | IllegalArgumentException e) {
                // Jeton invalide ou expiré : aucune authentification n'est établie
                SecurityContextHolder.clearContext();
            }
        }
        filterChain.doFilter(request, response);
    }
}
