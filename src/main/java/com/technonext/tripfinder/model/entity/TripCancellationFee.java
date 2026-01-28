package com.technonext.tripfinder.model.entity;

import com.technonext.tripfinder.enam.*;
import com.technonext.tripfinder.model.entity.base.PublicIdEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "trip_cancellation_fee")
@Data
@EqualsAndHashCode(callSuper = true)
public class TripCancellationFee extends PublicIdEntity {

    @Column(name = "trip_search_id")
    private String tripSearchId;

    @Column(name = "trip_request_id")
    private String tripRequestId;

    @Column(name = "trip_id", nullable = false, unique = true)
    private String tripId;

    @Column(name = "user_id", nullable = false)
    private String userId;

    @Column(name = "paired_driver_id")
    private String pairedDriverId;

    @Enumerated(EnumType.STRING)
    @Column(name = "cancellation_fee_status")
    private CancellationFeeStatus cancellationFeeStatus;

    @Column(name = "service_details", columnDefinition = "jsonb")
    private String serviceDetails;

    @Column(name="adjusted_at")
    private Instant adjustedAt;

    @Column(name = "cancellation_fee")
    private BigDecimal cancellationFee;
}
