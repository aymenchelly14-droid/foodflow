package com.foodflow.backend.controller;

import com.foodflow.backend.dto.CategorieRequest;
import com.foodflow.backend.dto.CategorieResponse;
import com.foodflow.backend.dto.PlatRequest;
import com.foodflow.backend.dto.PlatResponse;
import com.foodflow.backend.service.MenuService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/gerant")
public class GestionMenuController {

    private final MenuService menuService;

    public GestionMenuController(MenuService menuService) {
        this.menuService = menuService;
    }

    // ----- Catégories -----

    @GetMapping("/categories")
    public List<CategorieResponse> listerCategories() {
        return menuService.listerCategories();
    }

    @PostMapping("/categories")
    @ResponseStatus(HttpStatus.CREATED)
    public CategorieResponse creerCategorie(@Valid @RequestBody CategorieRequest requete) {
        return menuService.creerCategorie(requete);
    }

    @PutMapping("/categories/{id}")
    public CategorieResponse modifierCategorie(@PathVariable("id") Long id,
                                               @Valid @RequestBody CategorieRequest requete) {
        return menuService.modifierCategorie(id, requete);
    }

    @PatchMapping("/categories/{id}/statut")
    public CategorieResponse changerStatutCategorie(@PathVariable("id") Long id,
                                                    @RequestParam("actif") boolean actif) {
        return menuService.changerStatutCategorie(id, actif);
    }

    // ----- Plats -----

    @GetMapping("/plats")
    public List<PlatResponse> listerPlats() {
        return menuService.listerPlats();
    }

    @PostMapping("/plats")
    @ResponseStatus(HttpStatus.CREATED)
    public PlatResponse creerPlat(@Valid @RequestBody PlatRequest requete) {
        return menuService.creerPlat(requete);
    }

    @PutMapping("/plats/{id}")
    public PlatResponse modifierPlat(@PathVariable("id") Long id,
                                     @Valid @RequestBody PlatRequest requete) {
        return menuService.modifierPlat(id, requete);
    }

    @PatchMapping("/plats/{id}/statut")
    public PlatResponse changerDisponibilitePlat(@PathVariable("id") Long id,
                                                 @RequestParam("disponible") boolean disponible) {
        return menuService.changerDisponibilitePlat(id, disponible);
    }
}
