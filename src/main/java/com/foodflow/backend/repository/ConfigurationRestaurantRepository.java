package com.foodflow.backend.repository;

import com.foodflow.backend.domain.ConfigurationRestaurantEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConfigurationRestaurantRepository extends JpaRepository<ConfigurationRestaurantEntity, Long> {
}
