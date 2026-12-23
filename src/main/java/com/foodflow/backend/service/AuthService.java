package com.foodflow.backend.service;

import com.foodflow.backend.domain.Role;
import com.foodflow.backend.domain.Utilisateur;
import com.foodflow.backend.dto.AuthResponse;
import com.foodflow.backend.dto.ConnexionRequest;
import com.foodflow.backend.dto.InscriptionRequest;
import com.foodflow.backend.exception.ApiException;
import com.foodflow.backend.repository.UtilisateurRepository;
import com.foodflow.backend.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UtilisateurRepository utilisateurRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse inscrire(InscriptionRequest requete) {
        if (utilisateurRepository.existsByEmail(requete.email())) {
            throw ApiException.conflit("Cet email est déjà utilisé.");
        }
        // Une inscription publique crée toujours un client (BF-12)
        Utilisateur utilisateur = utilisateurRepository.save(new Utilisateur(
                requete.nom(),
                requete.email(),
                passwordEncoder.encode(requete.motDePasse()),
                Role.CLIENT));
        return new AuthResponse(jwtService.genererToken(utilisateur), utilisateur.getRole().name());
    }

    @Transactional(readOnly = true)
    public AuthResponse connecter(ConnexionRequest requete) {
        Utilisateur utilisateur = utilisateurRepository.findByEmail(requete.email())
                .filter(u -> passwordEncoder.matches(requete.motDePasse(), u.getMotDePasseHache()))
                .orElseThrow(() -> ApiException.nonAutorise("Email ou mot de passe incorrect."));
        return new AuthResponse(jwtService.genererToken(utilisateur), utilisateur.getRole().name());
    }
}
