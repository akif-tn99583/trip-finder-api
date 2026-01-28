package com.technonext.tripfinder.repository;

import com.technonext.tripfinder.model.entity.TripSearchLocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TripSearchLocationRepository extends JpaRepository<TripSearchLocation, Long> {}