package com.technonext.tripfinder.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Builder
@Table(name = "trip_response")
public class TripResponse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "client_trip_request_id")
    private String clientTripRequestId;

    @Column(name = "session_id")
    private String sessionId;

    @Column(name = "status")
    private String status;

    @Column(name = "created_at")
    private String createdAt;

    @Column(name = "session_timeout_at")
    private String sessionTimeoutAt;

    @Column(name = "message")
    private String message;

    @Column(name = "session_timeout_minutes")
    private Integer sessionTimeoutMinutes;

}

