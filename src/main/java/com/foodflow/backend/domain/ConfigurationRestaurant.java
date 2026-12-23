package com.foodflow.backend.domain;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Singleton (CO-05), version « holder » paresseuse :
 * - l'instance est créée au premier appel de getInstance(), pas au chargement de la classe ;
 * - la création est thread-safe grâce à l'initialisation de classe garantie par la JVM ;
 * - chaque mise à jour remplace l'objet Parametres en une seule opération atomique.
 */
public final class ConfigurationRestaurant {

    private final AtomicReference<Parametres> parametres;

    private ConfigurationRestaurant() {
        this.parametres = new AtomicReference<>(
                new Parametres("09:00-23:00", new BigDecimal("0.19"), "TND"));
    }

    /** Le holder n'est chargé qu'à la première utilisation de getInstance(). */
    private static final class Holder {
        private static final ConfigurationRestaurant INSTANCE = new ConfigurationRestaurant();
    }

    public static ConfigurationRestaurant getInstance() {
        return Holder.INSTANCE;
    }

    /** Lecture sans verrou : renvoie toujours une configuration complète. */
    public Parametres getParametres() {
        return parametres.get();
    }

    /** Remplace la configuration active d'un seul coup, sans redémarrage (BF-11). */
    public void mettreAJour(String horaires, BigDecimal tauxTva, String devise) {
        parametres.set(new Parametres(horaires, tauxTva, devise));
    }

    /** Objet immuable : ses règles sont vérifiées à chaque création. */
    public record Parametres(String horaires, BigDecimal tauxTva, String devise) {

        public Parametres {
            Objects.requireNonNull(horaires, "Les horaires sont obligatoires.");
            Objects.requireNonNull(tauxTva, "Le taux de TVA est obligatoire.");
            Objects.requireNonNull(devise, "La devise est obligatoire.");
            if (tauxTva.signum() < 0 || tauxTva.compareTo(BigDecimal.ONE) > 0) {
                throw new IllegalArgumentException("Le taux de TVA doit être compris entre 0 et 1.");
            }
        }
    }
}