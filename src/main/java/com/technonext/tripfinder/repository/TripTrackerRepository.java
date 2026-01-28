package com.technonext.tripfinder.repository;

import com.technonext.tripfinder.enam.RatingStatus;
import com.technonext.tripfinder.enam.ServiceType;
import com.technonext.tripfinder.enam.TripStatus;
import com.technonext.tripfinder.model.dto.IDriverTripActivitySummery;
import com.technonext.tripfinder.model.dto.IUserTripActivityProjection;
import com.technonext.tripfinder.model.entity.TripTracker;
import io.lettuce.core.dynamic.annotation.Param;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.util.List;

@Repository
public interface TripTrackerRepository extends JpaRepository<TripTracker, Long> {
    TripTracker findByTripId(String tripRequestId);

    @Query(value = "SELECT * FROM trip_tracker WHERE user_id = ?1 AND status NOT IN ('CASH_COLLECTED','CANCELLED','PAIRED') LIMIT 1", nativeQuery = true)
    TripTracker findRunningTripByUserId(String userId);

    @Query(value = "SELECT * FROM trip_tracker WHERE paired_driver_id = ?1 AND status NOT IN ('CASH_COLLECTED','CANCELLED','PAIRED','END') LIMIT 1", nativeQuery = true)
    TripTracker findRunningTripByDriver(String userId);

    @Query(value = "SELECT * FROM trip_tracker WHERE paired_driver_id = ?1 AND status NOT IN ('CASH_COLLECTED','CANCELLED','PAIRED')", nativeQuery = true)
    List<TripTracker> findRunningTripByDriverId(String userId);

    @Query(value = "SELECT * FROM trip_tracker WHERE status NOT IN ('CASH_COLLECTED','PAIRED')", nativeQuery = true)
    List<TripTracker> findRunningTrip();

    @Query("SELECT t FROM TripTracker t WHERE t.pairedDriverId = :driverId " +
            "AND (COALESCE(:statuses, NULL) IS NULL OR t.status IN :statuses) " +
            "AND (CAST(:startDate AS timestamp) IS NULL OR t.pairedAt >= :startDate) " +
            "AND (CAST(:endDate AS timestamp) IS NULL OR t.pairedAt <= :endDate) " +
            "AND (CAST(:serviceType AS string) IS NULL OR t.service.serviceType = :serviceType)")
    Page<TripTracker> findDriverTripActivity(
            @Param("driverId") String driverId,
            @Param("statuses") List<TripStatus> statuses,
            @Param("startDate") Instant startDate,
            @Param("endDate") Instant endDate,
            @Param("serviceType") ServiceType serviceType,
            Pageable pageable
    );

    @Query("SELECT t FROM TripTracker t WHERE t.userId = :userId " +
            "AND (COALESCE(:statuses, NULL) IS NULL OR t.status IN :statuses) " +
            "AND (CAST(:startDate AS timestamp) IS NULL OR t.pairedAt >= :startDate) " +
            "AND (CAST(:endDate AS timestamp) IS NULL OR t.pairedAt <= :endDate) " +
            "AND (CAST(:serviceType AS string) IS NULL OR t.service.serviceType = :serviceType)")
    Page<TripTracker> findUserTripActivity(
            @Param("userId") String userId,
            @Param("statuses") List<TripStatus> statuses,
            @Param("startDate") Instant startDate,
            @Param("endDate") Instant endDate,
            @Param("serviceType") ServiceType serviceType,
            Pageable pageable
    );

    @Query(value = """
        SELECT
            t.trip_id  AS tripId,
            t.status  AS status, 
            TO_CHAR(t.paired_at, 'Mon DD') AS formattedDate,
            TO_CHAR(t.paired_at, 'FMDay') AS dayOfWeek,
            TO_CHAR(t.paired_at, 'HH12:MI AM') AS rideTime,
            TO_CHAR(t.paired_at, 'DD/MM/YY') AS date,
            TO_CHAR(t.paired_at, 'Mon DD FMDay') AS fullDisplay,
            t.final_fare AS finalFare,
            t.paired_at AS pairedAt,
            t.payment_method AS paymentMethod,
            t.service_type AS serviceType,
            t.service_option AS serviceOption,
            t.service_category AS serviceCategory,
            t.booking_type AS bookingType,
            t.trip_type AS tripType,
            t.schedule_type AS scheduleType,
            t.rating_by_driver_status AS ratingByDriverToUser,
            t.rating_by_user_status AS ratingByUserToDriver,
            t.rating_value_by_user AS ratingValueByUser,
            t.rating_value_by_driver AS ratingValueByDriver,    
            t.rating_id AS ratingId
        FROM trip_tracker t
        WHERE t.paired_driver_id = :driverId
          AND (:status is null or t.status = :status)
          AND t.paired_at IS NOT NULL
          AND t.paired_at >= COALESCE(:startDate, t.paired_at)
          AND t.paired_at <= COALESCE(:endDate,   t.paired_at)
        ORDER BY t.paired_at DESC
    """, nativeQuery = true)
    List<IDriverTripActivitySummery> findDriverTripActivitySummery(
            @Param("driverId") String driverId,
            @Param("status") String status,
            @Param("startDate") Instant startDate,
            @Param("endDate") Instant endDate
    );

//    @Query(value = """
//        SELECT
//            t.trip_id AS tripId,
//            t.status AS status,
//            TO_CHAR(t.paired_at, 'DD Mon') AS formattedDate,
//            TO_CHAR(t.paired_at, 'FMDay') AS dayOfWeek,
//            TO_CHAR(t.paired_at, 'HH12:MI AM') AS rideTime,
//            TO_CHAR(t.paired_at, 'DD/MM/YY') AS date,
//            TO_CHAR(t.paired_at, 'FMDay DD, Mon') AS displayDate,
//            t.final_fare AS finalFare,
//            t.paired_at AS pairedAt,
//            t.payment_method AS paymentMethod,
//            t.service_type AS serviceType,
//            t.service_option AS serviceOption,
//            t.service_category AS serviceCategory,
//            t.booking_type AS bookingType,
//            t.trip_type AS tripType,
//            t.schedule_type AS scheduleType,
//            ttl.address AS address,
//            ttl.geocode_name AS geocodeName
//        FROM trip_tracker t
//        INNER JOIN trip_tracker_location ttl
//            ON t.id = ttl.trip_tracker_id
//        WHERE t.user_id = :userId
//          AND t.status in ('END', 'CASH_COLLECTED', 'CANCELLED')
//          AND t.paired_at IS NOT NULL
//          AND t.paired_at >= :startDate
//          AND t.paired_at <= :endDate
//        ORDER BY t.paired_at DESC
//        """, nativeQuery = true)
//    List<IUserTripActivityProjection> findUserTripActivitySummery(
//            @Param("userId") String userId,
//            @Param("startDate") Instant startDate,
//            @Param("endDate") Instant endDate
//    );

    @Query(value = """
        SELECT
            t.trip_id AS tripId,
            t.status AS status,
            t.final_fare AS finalFare,
            t.paired_at AS pairedAt,
            t.payment_method AS paymentMethod,
            t.service_type AS serviceType,
            t.service_option AS serviceOption,
            t.service_category AS serviceCategory,
            t.booking_type AS bookingType,
            t.trip_type AS tripType,
            t.schedule_type AS scheduleType,
            ttl.address AS address,
            ttl.geocode_name AS geocodeName,
            t.rating_by_driver_status AS ratingByDriverToUser,
            t.rating_by_user_status AS ratingByUserToDriver,
            t.rating_id AS ratingId        
        FROM trip_tracker t
        INNER JOIN trip_tracker_location ttl
            ON t.id = ttl.trip_tracker_id
        WHERE t.user_id = :userId
          AND ttl.location_type = 'DROP'
          AND ttl.active is true        
          AND t.status in ('END', 'CASH_COLLECTED', 'CANCELLED')
          AND (:serviceType is null or t.service_type = :serviceType)
          AND t.paired_at IS NOT NULL
          AND t.paired_at >= COALESCE(:startDate, t.paired_at)
          AND t.paired_at <= COALESCE(:endDate,   t.paired_at)
        ORDER BY t.paired_at DESC
        """, nativeQuery = true)
    List<IUserTripActivityProjection> findUserTripActivitySummery(
            @Param("userId") String userId,
            @Param("serviceType") String serviceType,
            @Param("startDate") Instant startDate,
            @Param("endDate") Instant endDate
    );


}
