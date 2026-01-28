package com.technonext.tripfinder.repository;

import com.technonext.tripfinder.model.entity.TripSearchResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TripSearchResponseRepository extends JpaRepository<TripSearchResponse, Long> {
}
