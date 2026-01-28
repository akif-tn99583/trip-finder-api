package com.technonext.tripfinder.repository;

import com.technonext.tripfinder.model.entity.TripRequestLocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TripRequestLocationRepository extends JpaRepository<TripRequestLocation, Long> {}