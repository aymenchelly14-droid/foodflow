package com.foodflow.backend.repository;

import com.foodflow.backend.domain.Commande;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CommandeRepository extends JpaRepository<Commande, Long> {

    List<Commande> findByClientEmailOrderByDateCreationDesc(String email);
}