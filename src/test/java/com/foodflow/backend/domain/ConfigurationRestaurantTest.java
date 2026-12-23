package com.foodflow.backend.domain;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConfigurationRestaurantTest {

    @AfterEach
    void remettreValeursParDefaut() {
        // L'état est global : on restaure les valeurs après chaque test
        ConfigurationRestaurant.getInstance()
                .mettreAJour("09:00-23:00", new BigDecimal("0.19"), "TND");
    }

    @Test
    void getInstanceRenvoieToujoursLaMemeInstance() {
        assertSame(ConfigurationRestaurant.getInstance(), ConfigurationRestaurant.getInstance());
    }

    @Test
    void uneModificationEstVisibleDepuisTousLesAcces() {
        ConfigurationRestaurant.getInstance()
                .mettreAJour("10:00-22:00", new BigDecimal("0.13"), "TND");

        assertEquals(new BigDecimal("0.13"),
                ConfigurationRestaurant.getInstance().getParametres().tauxTva());
    }

    @Test
    void refuseUnTauxDeTvaHorsIntervalle() {
        assertThrows(IllegalArgumentException.class,
                () -> ConfigurationRestaurant.getInstance()
                        .mettreAJour("09:00-23:00", new BigDecimal("1.50"), "TND"));
    }

    @Test
    void lectureEtEcritureConcurrentesRestentCoherentes() throws Exception {
        ExecutorService executeur = Executors.newFixedThreadPool(8);
        try {
            List<Future<?>> taches = new ArrayList<>();
            for (int i = 0; i < 8; i++) {
                final int numero = i;
                taches.add(executeur.submit(() -> {
                    for (int k = 0; k < 1000; k++) {
                        ConfigurationRestaurant.getInstance()
                                .mettreAJour("H" + numero, new BigDecimal("0.0" + numero), "TND");
                        ConfigurationRestaurant.Parametres p =
                                ConfigurationRestaurant.getInstance().getParametres();
                        assertNotNull(p);
                        assertTrue(p.horaires().startsWith("H") || p.horaires().equals("09:00-23:00"));
                    }
                }));
            }
            for (Future<?> tache : taches) {
                tache.get();
            }
        } finally {
            executeur.shutdown();
        }
    }
}