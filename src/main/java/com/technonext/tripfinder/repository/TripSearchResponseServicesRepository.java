package com.technonext.tripfinder.repository;

import com.technonext.tripfinder.model.entity.TripSearchResponseServices;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TripSearchResponseServicesRepository extends JpaRepository<TripSearchResponseServices, Long> {
}
