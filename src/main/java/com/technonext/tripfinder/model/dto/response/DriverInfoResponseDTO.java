package com.technonext.tripfinder.model.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.enam.*;
import com.technonext.tripfinder.model.dto.request.DriverPreferredDestinationDTO;
import com.technonext.tripfinder.model.dto.request.VehicleDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;


@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DriverInfoResponseDTO {

    // Basic information (visible to all roles)
    @JsonProperty("driver_id")
    private String driverId;
    @JsonProperty("name")
    private String name;
    @JsonProperty("mobile_number")
    private String mobileNumber;
    @JsonProperty("email")
    private String email;
    @JsonProperty("profile_picture_path")
    private String profilePicturePath;
    @JsonProperty("account_status")
    private AccountStatus accountStatus;
    @JsonProperty("availability_status")
    private AvailabilityStatus availabilityStatus;
    @JsonProperty("registration_status")
    private RegistrationStatus registrationStatus;
    @JsonProperty("rating")
    private Double rating;
    @JsonProperty("total_ride")
    private String totalRide;

    // Extended information (visible to ADMIN and DRIVER roles)
    @JsonProperty("country_code")
    private String countryCode;

    @JsonProperty("city_code")
    private String cityCode;

    @JsonProperty("city_name")
    private String cityName;

    @JsonProperty("service_type_code")
    private String serviceTypeCode;

    @JsonProperty("service_type_name")
    private String serviceTypeName;

    @JsonProperty("license_required")
    private Boolean licenseRequired;

    @JsonProperty("referral_code")
    private String referralCode;

    @JsonProperty("used_referral_code")
    private String usedReferralCode;

    @JsonProperty("suspension_status")
    private SuspensionStatus suspensionStatus;

    @JsonProperty("subscription_status")
    private SubscriptionStatus subscriptionStatus;

    @JsonProperty("primary_login_method")
    private PrimaryLoginMethod primaryLoginMethod;

    @JsonProperty("social_auth_provider")
    private SocialAuthProvider socialAuthProvider;

    @JsonProperty("social_id")
    private String socialId;

    // Admin-only information (visible only to ADMIN role)
    @JsonProperty("created_at")
    private Instant createdAt;

    @JsonProperty("updated_at")
    private Instant updatedAt;

    @JsonProperty("roles")
    private String[] roles;

    @JsonProperty("account_status_details")
    private DriverAccountStatusResponse accountStatusDetails;

    @JsonProperty("preferred_destinations")
    private DriverPreferredDestinationDTO preferredDestinations;

    @JsonProperty("assigned_vehicle")
    private VehicleDTO assignedVehicle;

    @JsonProperty("preferences")
    private DriverPreferencesDTO preferences;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class DriverPreferencesDTO {
        @JsonProperty("services")
        private List<ServicePreferenceDTO> services;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class ServicePreferenceDTO {
        @JsonProperty("category")
        private String category;

        @JsonProperty("preferences")
        private List<PreferenceItemDTO> preferences;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class PreferenceItemDTO {
        @JsonProperty("name")
        private String name;
    }

}
