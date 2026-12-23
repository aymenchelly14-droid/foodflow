package com.foodflow.backend.service;

import com.foodflow.backend.domain.Categorie;
import com.foodflow.backend.domain.Plat;
import com.foodflow.backend.dto.CategorieRequest;
import com.foodflow.backend.dto.CategorieResponse;
import com.foodflow.backend.dto.ElementPlatDto;
import com.foodflow.backend.dto.PlatRequest;
import com.foodflow.backend.dto.PlatResponse;
import com.foodflow.backend.exception.ApiException;
import com.foodflow.backend.repository.CategorieRepository;
import com.foodflow.backend.repository.PlatRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.TreeSet;

@Service
public class MenuService {

    private final CategorieRepository categorieRepository;
    private final PlatRepository platRepository;

    public MenuService(CategorieRepository categorieRepository, PlatRepository platRepository) {
        this.categorieRepository = categorieRepository;
        this.platRepository = platRepository;
    }

    // ----- Catalogue client (BF-01) -----

    @Transactional(readOnly = true)
    public List<PlatResponse> consulterCatalogueClient() {
        return platRepository.trouverCatalogueClient().stream()
                .map(this::versPlatResponse)
                .toList();
    }

    // ----- Catégories (BF-02) -----

    @Transactional(readOnly = true)
    public List<CategorieResponse> listerCategories() {
        return categorieRepository.findAllByOrderByNomAsc().stream()
                .map(this::versCategorieResponse)
                .toList();
    }

    @Transactional
    public CategorieResponse creerCategorie(CategorieRequest requete) {
        verifierNomCategorieUnique(requete.nom(), null);
        return versCategorieResponse(categorieRepository.save(new Categorie(requete.nom())));
    }

    @Transactional
    public CategorieResponse modifierCategorie(Long id, CategorieRequest requete) {
        Categorie categorie = trouverCategorie(id);
        verifierNomCategorieUnique(requete.nom(), id);
        categorie.modifierNom(requete.nom());
        return versCategorieResponse(categorie);
    }

    @Transactional
    public CategorieResponse changerStatutCategorie(Long id, boolean actif) {
        Categorie categorie = trouverCategorie(id);
        categorie.changerStatut(actif);
        return versCategorieResponse(categorie);
    }

    // ----- Plats (BF-02) -----

    @Transactional(readOnly = true)
    public List<PlatResponse> listerPlats() {
        return platRepository.findAllByOrderByNomAsc().stream()
                .map(this::versPlatResponse)
                .toList();
    }

    @Transactional
    public PlatResponse creerPlat(PlatRequest requete) {
        Categorie categorie = trouverCategorieActive(requete.categorieId());
        Plat plat = new Plat(requete.nom(), requete.description(), requete.prix(), categorie);
        appliquerDonneesPlat(plat, requete, categorie);
        return versPlatResponse(platRepository.save(plat));
    }

    @Transactional
    public PlatResponse modifierPlat(Long id, PlatRequest requete) {
        Plat plat = trouverPlat(id);
        Categorie categorie = trouverCategorieActive(requete.categorieId());
        appliquerDonneesPlat(plat, requete, categorie);
        return versPlatResponse(plat);
    }

    @Transactional
    public PlatResponse changerDisponibilitePlat(Long id, boolean disponible) {
        Plat plat = trouverPlat(id);
        plat.changerDisponibilite(disponible);
        return versPlatResponse(plat);
    }

    // ----- Méthodes privées -----

    private void appliquerDonneesPlat(Plat plat, PlatRequest requete, Categorie categorie) {
        Set<String> allergenes = requete.allergenes() == null ? Set.of() : requete.allergenes();
        plat.mettreAJour(requete.nom(), requete.description(), requete.prix(), categorie, allergenes);

        plat.viderOptions();
        for (ElementPlatDto option : elementsOuVide(requete.options())) {
            plat.ajouterOption(option.libelle(), option.prix());
        }

        plat.viderSupplements();
        for (ElementPlatDto supplement : elementsOuVide(requete.supplements())) {
            plat.ajouterSupplement(supplement.libelle(), supplement.prix());
        }
    }

    private List<ElementPlatDto> elementsOuVide(List<ElementPlatDto> elements) {
        return elements == null ? List.of() : elements;
    }

    private Categorie trouverCategorie(Long id) {
        return categorieRepository.findById(id)
                .orElseThrow(() -> ApiException.introuvable("Catégorie introuvable."));
    }

    private Categorie trouverCategorieActive(Long id) {
        return categorieRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> ApiException.regle("La catégorie est introuvable ou désactivée."));
    }

    private Plat trouverPlat(Long id) {
        return platRepository.findById(id)
                .orElseThrow(() -> ApiException.introuvable("Plat introuvable."));
    }

    private void verifierNomCategorieUnique(String nom, Long idExclu) {
        boolean existe = (idExclu == null)
                ? categorieRepository.existsByNomIgnoreCase(nom)
                : categorieRepository.existsByNomIgnoreCaseAndIdNot(nom, idExclu);
        if (existe) {
            throw ApiException.conflit("Une catégorie porte déjà ce nom.");
        }
    }

    private CategorieResponse versCategorieResponse(Categorie categorie) {
        return new CategorieResponse(categorie.getId(), categorie.getNom(), categorie.isActive());
    }

    private PlatResponse versPlatResponse(Plat plat) {
        List<ElementPlatDto> options = plat.getOptions().stream()
                .map(o -> new ElementPlatDto(o.getLibelle(), o.getPrix()))
                .toList();
        List<ElementPlatDto> supplements = plat.getSupplements().stream()
                .map(s -> new ElementPlatDto(s.getLibelle(), s.getPrix()))
                .toList();
        Set<String> allergenes = new TreeSet<>(plat.getAllergenes());
        String imageUrl = plat.getImageNom() == null ? null : "/images/plats/" + plat.getImageNom();
        return new PlatResponse(
                plat.getId(),
                plat.getNom(),
                plat.getDescription(),
                plat.getPrix(),
                plat.isDisponible(),
                plat.getCategorie().getId(),
                plat.getCategorie().getNom(),
                allergenes,
                options,
                supplements,
                imageUrl);
    }
}
