package com.technonext.tripfinder.repository;

import com.technonext.tripfinder.enam.CancellationFeeStatus;
import com.technonext.tripfinder.model.entity.TripCancellationFee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface TripCancellationFeeRepository extends JpaRepository<TripCancellationFee, Long> {

    @Query("SELECT t FROM TripCancellationFee t WHERE t.userId = :userId AND t.cancellationFeeStatus = :cancellationFeeStatus")
    List<TripCancellationFee> findAllByUserIdAndStatus(String userId, CancellationFeeStatus cancellationFeeStatus);

    @Modifying
    @Query("UPDATE TripCancellationFee t SET t.cancellationFeeStatus = :newCancellationFeeStatus, t.adjustedAt = :now " +
            "WHERE t.userId = :userId AND t.cancellationFeeStatus = :inProgress" )
    void updateCancellationFeeStatus(@Param("userId") String userId,
                                     @Param("newCancellationFeeStatus") CancellationFeeStatus newCancellationFeeStatus,
                                     @Param("inProgress") CancellationFeeStatus inProgress, Instant now);
}
