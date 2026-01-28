package com.technonext.tripfinder.model.entity;

import com.technonext.tripfinder.enam.*;
import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class SuggestedServiceMapping {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "suggested_service_id")
    private SuggestedService suggestedService;

    @Enumerated(EnumType.STRING)
    private ServiceType serviceType;

    @Enumerated(EnumType.STRING)
    private ServiceOption serviceOption;

    @Enumerated(EnumType.STRING)
    private BookingType bookingType;

    @Enumerated(EnumType.STRING)
    private ScheduleType scheduleType;

    @Enumerated(EnumType.STRING)
    private ServiceCategory serviceCategory;

    @Enumerated(EnumType.STRING)
    private TripType tripType;

    private String displayName;

    private String description;

    @Column(columnDefinition = "BOOLEAN DEFAULT FALSE")
    private Boolean isStAdminBoosted;

    @Column(columnDefinition = "BOOLEAN DEFAULT FALSE")
    private Boolean isStoAdminBoosted;
}
