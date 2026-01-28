package com.technonext.tripfinder.repository;

import com.technonext.tripfinder.enam.TripRequestStatus;
import com.technonext.tripfinder.model.entity.TripRequest;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;


@Repository
public interface TripRequestRepository extends JpaRepository<TripRequest, Long> {

    TripRequest findByClientTripRequestId(String tripRequestId);

    @Query("""
       SELECT tr
       FROM TripRequest tr
            WHERE tr.userId = :userId
            AND tr.status = :status
            AND tr.requestedAt >= COALESCE(:fromTime, tr.requestedAt)
       ORDER BY tr.requestedAt DESC
       """)
    List<TripRequest> findRecentRequestedTrips(
            @Param("userId") String userId,
            @Param("status") TripRequestStatus status,
            @Param("fromTime") Instant fromTime
    );

}
