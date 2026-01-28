package com.technonext.tripfinder.repository;


import com.technonext.tripfinder.enam.ParticipantType;
import com.technonext.tripfinder.enam.TripState;
import com.technonext.tripfinder.model.entity.CancellationReason;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
@Repository
public interface CancellationReasonRepository extends JpaRepository<CancellationReason, Long> {

    /**
     * Find all cancellation reasons with optional filters
     */
    @Query("SELECT cr FROM CancellationReason cr WHERE " +
            "cr.isActive = true AND " +
            "(:participantType IS NULL OR cr.participantType = :participantType) AND " +
            "(:tripState IS NULL OR cr.tripState = :tripState)")
    List<CancellationReason> findAllWithFilters(
            @Param("participantType") ParticipantType participantType,
            @Param("tripState") TripState tripState
    );

    /**
     * Find by ID (including soft deleted records)
     */
    Optional<CancellationReason> findById(Long id);

    /**
     * Find active reasons by trip state
     */
    List<CancellationReason> findByIsActiveTrueAndTripState(TripState tripState);

}
