package com.foodflow.backend.controller;

import com.foodflow.backend.dto.PlatResponse;
import com.foodflow.backend.service.MenuService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/catalogue")
public class CatalogueController {

    private final MenuService menuService;

    public CatalogueController(MenuService menuService) {
        this.menuService = menuService;
    }

    @GetMapping("/plats")
    public List<PlatResponse> consulterCatalogue() {
        return menuService.consulterCatalogueClient();
    }
}
