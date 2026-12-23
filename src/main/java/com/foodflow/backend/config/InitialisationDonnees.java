package com.foodflow.backend.config;

import com.foodflow.backend.domain.Role;
import com.foodflow.backend.domain.Utilisateur;
import com.foodflow.backend.repository.UtilisateurRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Crée les comptes gérant et cuisinier au démarrage.
 * Un compte n'est créé que si son mot de passe est fourni et si l'email n'existe pas encore.
 */
@Component
public class InitialisationDonnees implements CommandLineRunner {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;
    private final String emailGerant;
    private final String motDePasseGerant;
    private final String emailCuisinier;
    private final String motDePasseCuisinier;

    public InitialisationDonnees(UtilisateurRepository utilisateurRepository,
                                 PasswordEncoder passwordEncoder,
                                 @Value("${foodflow.init.gerant.email}") String emailGerant,
                                 @Value("${foodflow.init.gerant.motdepasse}") String motDePasseGerant,
                                 @Value("${foodflow.init.cuisinier.email}") String emailCuisinier,
                                 @Value("${foodflow.init.cuisinier.motdepasse}") String motDePasseCuisinier) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailGerant = emailGerant;
        this.motDePasseGerant = motDePasseGerant;
        this.emailCuisinier = emailCuisinier;
        this.motDePasseCuisinier = motDePasseCuisinier;
    }

    @Override
    public void run(String... args) {
        creerSiAbsent("Gérant FoodFlow", emailGerant, motDePasseGerant, Role.GERANT);
        creerSiAbsent("Cuisinier FoodFlow", emailCuisinier, motDePasseCuisinier, Role.CUISINIER);
    }

    private void creerSiAbsent(String nom, String email, String motDePasse, Role role) {
        if (motDePasse == null || motDePasse.isBlank() || utilisateurRepository.existsByEmail(email)) {
            return;
        }
        utilisateurRepository.save(new Utilisateur(nom, email, passwordEncoder.encode(motDePasse), role));
    }
}
