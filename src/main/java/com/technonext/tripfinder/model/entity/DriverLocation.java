package com.technonext.tripfinder.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.enam.ServiceOption;
import com.technonext.tripfinder.enam.ServiceType;
import com.technonext.tripfinder.model.dto.LatLng;
import com.technonext.tripfinder.model.dto.request.VehicleDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Builder
@Table(name = "driver_location")
public class DriverLocation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "driver_id")
    private String driverId;

    @Column(name = "driver_name")
    private String driverName;

    @Schema(description = "Latitude", example = "23.789715")
    private Double latitude;

    @Schema(description = "Longitude", example = "90.414161")
    private Double longitude;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "trip_request_id", nullable = false)
    private TripRequest tripRequest;

    @Embedded
    private VehicleDTO assignedVehicle;

    @Embeddable
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class VehicleDTO {

        @Enumerated(EnumType.STRING)
        @Column(name = "service_type")
        private ServiceType serviceType;

        @Enumerated(EnumType.STRING)
        @Column(name = "service_option")
        private ServiceOption serviceOption;

        @Column(name = "vehicle_name")
        private String vehicleName;

        @Column(name = "vehicle_model")
        private String vehicleModel;

        @Column(name = "vehicle_brand")
        private String vehicleBrand;

        @Column(name = "vehicle_year")
        private Integer vehicleYear;

        @Column(name = "vehicle_color")
        private String vehicleColor;

        @Column(name = "number_plate")
        private String numberPlate;

    }

}
