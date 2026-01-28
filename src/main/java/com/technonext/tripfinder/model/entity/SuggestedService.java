package com.technonext.tripfinder.model.entity;

import com.technonext.tripfinder.enam.ServiceCategory;
import com.technonext.tripfinder.enam.TripType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class SuggestedService {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String suggestedServiceName;

    private String suggestedServiceCode;

    @Enumerated(EnumType.STRING)
    private TripType tripType;

    @Enumerated(EnumType.STRING)
    private ServiceCategory serviceCategory;

    private String imageUrl;

    private boolean isAdminBoosted;

    private String deepLink;

    private boolean active;
}
