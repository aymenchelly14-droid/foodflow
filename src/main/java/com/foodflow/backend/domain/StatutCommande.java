package com.foodflow.backend.domain;

/** Statuts du cycle de vie d'une commande (BF-04, Sprint 3 pour la cuisine). */
public enum StatutCommande {
    RECUE,
    EN_PREPARATION,
    PRETE,
    LIVREE,
    ANNULEE
}