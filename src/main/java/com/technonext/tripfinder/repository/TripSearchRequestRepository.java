package com.technonext.tripfinder.repository;

import com.technonext.tripfinder.model.entity.TripSearchRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TripSearchRequestRepository extends JpaRepository<TripSearchRequest, Long> {}
