package com.technonext.tripfinder.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.data.cassandra.core.cql.PrimaryKeyType;
import org.springframework.data.cassandra.core.mapping.Column;
import org.springframework.data.cassandra.core.mapping.PrimaryKeyColumn;
import org.springframework.data.cassandra.core.mapping.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Table("trip_request")
public record TripRequestV1(

        @PrimaryKeyColumn(name = "trip_request_id", ordinal = 0, type = PrimaryKeyType.PARTITIONED)
        UUID tripRequestId,

        @PrimaryKeyColumn(name = "timestamp", ordinal = 1, type = PrimaryKeyType.CLUSTERED)
        Instant timestamp,

        @Column("user_id")
        String userId,

        @Column("participants_id")
        String participantsId,

        @Column("passenger_type")
        String passengerType,

        @Column("trip_type")
        String tripType,

        @Column("booking_type")
        String bookingType,

        @Column("pick_up_time")
        Instant pickUpTime,

        @JsonProperty("service_type")
        String serviceType,

        @Column("service_option")
        String serviceOption,

        @Column(" service_category")
        String serviceCategory,

        @Column("schedule_type")
        String scheduleType,

        @Column("status")
        String status,

        @Column("fare")
        BigDecimal fare,

        @Column("description")
        String description,

        @Column("user_name")
        String userName,

        @Column("profile_img")
        String profileImg,

        @Column("user_rating")
        double userRating,

        @Column("pickup_distance")
        String pickUpDistance,

        @Column("pickup_location")
        String pickUpLocation,

        @Column("pickup_lat")
        double pickUpLat,

        @Column("pickup_long")
        double pickUpLong,

        @Column("dropoff_time")
        String dropOffTime,

        @Column("dropoff_distance")
        String dropOffDistance,

        @Column("dropoff_location")
        String dropOffLocation,

        @Column("dropoff_lat")
        double dropOffLat,

        @Column("dropoff_long")
        double dropOffLong,

        @Column("timeout")
        int timeout,

        @Column("h3_index")
        String h3Index
) {}

