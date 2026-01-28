package com.technonext.tripfinder.repository;

import com.technonext.tripfinder.model.entity.TripResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TripResponseRepository extends JpaRepository<TripResponse, Long> {
    Optional<TripResponse> findByClientTripRequestId(String clientTripRequestId);

    Optional<TripResponse> findBySessionId(String sessionId);
}
