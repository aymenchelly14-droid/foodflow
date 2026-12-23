package com.foodflow.backend.controller;

import com.foodflow.backend.dto.CommandeRequest;
import com.foodflow.backend.dto.CommandeResponse;
import com.foodflow.backend.dto.RecommandationResponse;
import com.foodflow.backend.service.CommandeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/commandes")
public class CommandeController {

    private final CommandeService commandeService;

    public CommandeController(CommandeService commandeService) {
        this.commandeService = commandeService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CommandeResponse valider(Authentication authentification,
                                    @Valid @RequestBody CommandeRequest requete) {
        return commandeService.valider(authentification.getName(), requete);
    }

    @GetMapping("/mes-commandes")
    public List<CommandeResponse> mesCommandes(Authentication authentification) {
        return commandeService.mesCommandes(authentification.getName());
    }

    @PostMapping("/{id}/recommander")
    public RecommandationResponse recommander(Authentication authentification,
                                              @PathVariable("id") Long id) {
        return commandeService.recommander(authentification.getName(), id);
    }
}