package com.foodflow.backend.repository;

import com.foodflow.backend.domain.Plat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface PlatRepository extends JpaRepository<Plat, Long> {

    List<Plat> findAllByOrderByNomAsc();

    // Catalogue client : seuls les plats disponibles dans une catégorie active (BF-01)
    @Query("select p from Plat p join p.categorie c "
            + "where c.active = true and p.disponible = true "
            + "order by c.nom asc, p.nom asc")
    List<Plat> trouverCatalogueClient();
}
