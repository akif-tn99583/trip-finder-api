package com.technonext.tripfinder.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.enam.*;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "trip_search_response_promo")
public class TripSearchResponsePromo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "trip_search_response_services_id", nullable = false)
    private TripSearchResponseServices tripSearchResponseServices;

    @Column(name = "campaign_id")
    private String campaignId;

    @Column(name = "campaign_name")
    private String campaignName;

    @Column(name = "promo_code")
    private String promoCode;

    @Column(name = "promo_type")
    private String promoType;

    @Column(name = "discount_display")
    private String discountDisplay;

}



