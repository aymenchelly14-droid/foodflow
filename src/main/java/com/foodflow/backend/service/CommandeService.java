package com.foodflow.backend.service;

import com.foodflow.backend.domain.Commande;
import com.foodflow.backend.domain.CommandeBuilder;
import com.foodflow.backend.domain.ConfigurationRestaurant;
import com.foodflow.backend.domain.LigneCommande;
import com.foodflow.backend.domain.Option;
import com.foodflow.backend.domain.Plat;
import com.foodflow.backend.domain.Supplement;
import com.foodflow.backend.domain.Utilisateur;
import com.foodflow.backend.dto.CommandeRequest;
import com.foodflow.backend.dto.CommandeResponse;
import com.foodflow.backend.dto.ElementPlatDto;
import com.foodflow.backend.dto.LigneCommandeRequest;
import com.foodflow.backend.dto.LigneCommandeResponse;
import com.foodflow.backend.dto.RecommandationResponse;
import com.foodflow.backend.exception.ApiException;
import com.foodflow.backend.repository.CommandeRepository;
import com.foodflow.backend.repository.PlatRepository;
import com.foodflow.backend.repository.UtilisateurRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class CommandeService {

    private final CommandeRepository commandeRepository;
    private final PlatRepository platRepository;
    private final UtilisateurRepository utilisateurRepository;

    public CommandeService(CommandeRepository commandeRepository,
                           PlatRepository platRepository,
                           UtilisateurRepository utilisateurRepository) {
        this.commandeRepository = commandeRepository;
        this.platRepository = platRepository;
        this.utilisateurRepository = utilisateurRepository;
    }

    /**
     * Validation de commande (BF-04). Une seule transaction (NF-03) :
     * vérification des dispos, recalcul des prix côté serveur, snapshot de la config,
     * construction via le Builder puis sauvegarde.
     */
    @Transactional
    public CommandeResponse valider(String emailClient, CommandeRequest requete) {
        Utilisateur client = utilisateurRepository.findByEmail(emailClient)
                .orElseThrow(() -> ApiException.nonAutorise("Utilisateur introuvable."));

        ConfigurationRestaurant.Parametres config =
                ConfigurationRestaurant.getInstance().getParametres();

        CommandeBuilder builder = new CommandeBuilder(
                client, requete.modeService(), requete.modePaiement(),
                config.tauxTva(), config.devise());

        for (LigneCommandeRequest ligneRequete : requete.lignes()) {
            builder.ajouterLigne(construireLigne(ligneRequete));
        }

        Commande commande = builder.build();
        return versResponse(commandeRepository.save(commande));
    }

    @Transactional(readOnly = true)
    public List<CommandeResponse> mesCommandes(String emailClient) {
        return commandeRepository.findByClientEmailOrderByDateCreationDesc(emailClient).stream()
                .map(this::versResponse)
                .toList();
    }

    /**
     * Recommandation (BF-06) : clone (Prototype) des lignes d'une commande passée,
     * prix rafraîchis depuis la carte courante, plats indisponibles signalés.
     */
    @Transactional(readOnly = true)
    public RecommandationResponse recommander(String emailClient, Long commandeId) {
        Commande source = commandeRepository.findById(commandeId)
                .filter(c -> c.getClient().getEmail().equals(emailClient))
                .orElseThrow(() -> ApiException.introuvable("Commande introuvable."));

        List<LigneCommandeResponse> lignes = new ArrayList<>();
        List<String> indisponibles = new ArrayList<>();

        for (LigneCommande originale : source.getLignes()) {
            Optional<Plat> platOpt = platRepository.findById(originale.getPlatId());
            if (platOpt.isEmpty() || !platOpt.get().isDisponible()) {
                indisponibles.add(originale.getNomPlat());
                continue;
            }
            Plat plat = platOpt.get();
            // Prototype : on clone la ligne puis on rafraîchit le prix courant
            LigneCommande copie = originale.clone();
            copie = new LigneCommande(plat.getId(), plat.getNom(), plat.getPrix(), copie.getQuantite());
            copie.getOptions().forEach(o -> {}); // no-op, conservé pour lisibilité
            for (var o : originale.getOptions()) copie.ajouterOption(o.getLibelle(), o.getPrix());
            for (var s : originale.getSupplements()) copie.ajouterSupplement(s.getLibelle(), s.getPrix());
            lignes.add(versLigneResponse(copie));
        }
        return new RecommandationResponse(lignes, indisponibles);
    }

    // ----- Méthodes privées -----

    private LigneCommande construireLigne(LigneCommandeRequest requete) {
        Plat plat = platRepository.findById(requete.platId())
                .orElseThrow(() -> ApiException.regle("Plat introuvable : " + requete.platId()));
        if (!plat.isDisponible() || !plat.getCategorie().isActive()) {
            throw ApiException.regle("Le plat « " + plat.getNom() + " » n'est plus disponible.");
        }

        LigneCommande ligne = new LigneCommande(
                plat.getId(), plat.getNom(), plat.getPrix(), requete.quantite());

        // Les options/suppléments sont revalidés contre la carte courante
        if (requete.options() != null) {
            for (ElementPlatDto choix : requete.options()) {
                Option officielle = plat.getOptions().stream()
                        .filter(o -> o.getLibelle().equals(choix.libelle()))
                        .findFirst()
                        .orElseThrow(() -> ApiException.regle(
                                "Option inconnue pour « " + plat.getNom() + " » : " + choix.libelle()));
                ligne.ajouterOption(officielle.getLibelle(), officielle.getPrix());
            }
        }
        if (requete.supplements() != null) {
            for (ElementPlatDto choix : requete.supplements()) {
                Supplement officiel = plat.getSupplements().stream()
                        .filter(s -> s.getLibelle().equals(choix.libelle()))
                        .findFirst()
                        .orElseThrow(() -> ApiException.regle(
                                "Supplément inconnu pour « " + plat.getNom() + " » : " + choix.libelle()));
                ligne.ajouterSupplement(officiel.getLibelle(), officiel.getPrix());
            }
        }
        return ligne;
    }

    private CommandeResponse versResponse(Commande commande) {
        return new CommandeResponse(
                commande.getId(),
                commande.getDateCreation(),
                commande.getStatut(),
                commande.getModeService(),
                commande.getModePaiement(),
                commande.getTotalHt(),
                commande.getTauxTva(),
                commande.getTotalTtc(),
                commande.getDevise(),
                commande.getLignes().stream().map(this::versLigneResponse).toList());
    }

    private LigneCommandeResponse versLigneResponse(LigneCommande ligne) {
        List<ElementPlatDto> options = ligne.getOptions().stream()
                .map(o -> new ElementPlatDto(o.getLibelle(), o.getPrix()))
                .toList();
        List<ElementPlatDto> supplements = ligne.getSupplements().stream()
                .map(s -> new ElementPlatDto(s.getLibelle(), s.getPrix()))
                .toList();
        return new LigneCommandeResponse(
                ligne.getPlatId(), ligne.getNomPlat(), ligne.getPrixUnitaire(),
                ligne.getQuantite(), options, supplements, ligne.sousTotal());
    }
}