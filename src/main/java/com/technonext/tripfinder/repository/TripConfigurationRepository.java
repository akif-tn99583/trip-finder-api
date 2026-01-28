package com.technonext.tripfinder.repository;

import com.technonext.tripfinder.model.entity.TripConfiguration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TripConfigurationRepository extends JpaRepository<TripConfiguration, Long> {
    List<TripConfiguration> findByName(String name);
}
