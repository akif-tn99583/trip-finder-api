package com.technonext.tripfinder.service.integration.impl;

import com.technonext.tripfinder.enam.*;
import com.technonext.tripfinder.model.dto.request.DriverDetailsListRequest;
import com.technonext.tripfinder.model.dto.request.DriverPreferredDestinationDTO;
import com.technonext.tripfinder.model.dto.request.VehicleDTO;
import com.technonext.tripfinder.model.dto.response.*;
import com.technonext.tripfinder.security.util.SecurityUtils;
import com.technonext.tripfinder.service.integration.DriverService;
import com.technonext.tripfinder.utils.WebClientUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static com.technonext.tripfinder.constants.Constant.DRIVER_SERVICE;
import static com.technonext.tripfinder.constants.Constant.ENDPOINT_DRIVER_DETAILS;

@Service
@RequiredArgsConstructor
public class DriverServiceImpl implements DriverService {

    private final WebClientUtils webClientUtils;
    private final SecurityUtils securityUtils;

    @Override
    public DriverInfoResponseDTO getDriverDetails() {
        ParameterizedTypeReference<ApiResponse<DriverInfoResponseDTO>> typeRef = new ParameterizedTypeReference<>() {
        };
        return webClientUtils.request(
                DRIVER_SERVICE,
                ENDPOINT_DRIVER_DETAILS,
                null,
                null,
                null,
                HttpMethod.GET,
                typeRef,
                securityUtils.getCurrentAccessTokenWithBearerPrefix(),
                null
        ).getData();
    }

    @Override
    public PaginatedResponse<DriverInfoResponseDTO> getDriversDetails(DriverDetailsListRequest driverDetailsListRequest, String token) {
        ParameterizedTypeReference<ApiResponse<PaginatedResponse<DriverInfoResponseDTO>>> typeRef = new ParameterizedTypeReference<>() {
        };
        return webClientUtils.request(
                DRIVER_SERVICE,
                ENDPOINT_DRIVER_DETAILS,
                null,
                null,
                driverDetailsListRequest,
                HttpMethod.POST,
                typeRef,
                token,
                null
        ).getData();
    }

    public List<DriverInfoResponseDTO> getAllDriverInfo() {
        List<DriverInfoResponseDTO> drivers = new ArrayList<>();

        //drivers.add(getDriverInfoFromList()); // Your existing method

        // Add more drivers with some changes
        drivers.add(getDriverInfoFromListBuilder("750664199546843136", "Alice Smith", true));
        drivers.add(getDriverInfoFromListBuilder("750943320356339712", "Bob Johnson", true));
        drivers.add(getDriverInfoFromListBuilder("750970956465426432", "Charlie Lee", false));
//        drivers.add(getDriverInfoFromListBuilder("751008862720745472", "David Kim"));
//        drivers.add(getDriverInfoFromListBuilder("751021815100776448", "Emma Davis"));

        return drivers;
    }

    // Helper method to create a driver with different ID and name
    private DriverInfoResponseDTO getDriverInfoFromListBuilder(String driverId, String name, boolean hasForwardDispatch) {
        DriverInfoResponseDTO base = getDriverInfoFromList();
        return DriverInfoResponseDTO.builder()
                .driverId(driverId)
                .name(name)
                .mobileNumber("+8801712345678")
                .email(name.toLowerCase().replace(" ", "") + "@example.com")
                .profilePicturePath("/images/drivers/" + driverId + ".jpg")
                .accountStatus(base.getAccountStatus())
                .availabilityStatus(base.getAvailabilityStatus())
                .registrationStatus(base.getRegistrationStatus())
                .rating(base.getRating())
                .totalRide(base.getTotalRide())
                .countryCode(base.getCountryCode())
                .cityCode(base.getCityCode())
                .cityName(base.getCityName())
                .serviceTypeCode(base.getServiceTypeCode())
                .serviceTypeName(base.getServiceTypeName())
                .licenseRequired(base.getLicenseRequired())
                .referralCode(base.getReferralCode())
                .usedReferralCode(base.getUsedReferralCode())
                .suspensionStatus(base.getSuspensionStatus())
                .subscriptionStatus(base.getSubscriptionStatus())
                .primaryLoginMethod(base.getPrimaryLoginMethod())
                .socialAuthProvider(base.getSocialAuthProvider())
                .socialId(base.getSocialId())
                .createdAt(base.getCreatedAt())
                .updatedAt(base.getUpdatedAt())
                .roles(base.getRoles())
                .accountStatusDetails(base.getAccountStatusDetails())
                .preferredDestinations(base.getPreferredDestinations())
                .assignedVehicle(base.getAssignedVehicle())
                .preferences(createPreferences(hasForwardDispatch))
                .build();
    }

    private DriverInfoResponseDTO.DriverPreferencesDTO createPreferences(boolean includeForwardDispatch) {
        List<DriverInfoResponseDTO.PreferenceItemDTO> preferenceItems = new ArrayList<>();

        // Always include Economic preference
        preferenceItems.add(
                DriverInfoResponseDTO.PreferenceItemDTO.builder()
                        .name("Economic")
                        .build()
        );

        // Conditionally include Forward Dispatch
        if (includeForwardDispatch) {
            preferenceItems.add(
                    DriverInfoResponseDTO.PreferenceItemDTO.builder()
                            .name("Forward Dispatch")
                            .build()
            );
        }

        return DriverInfoResponseDTO.DriverPreferencesDTO.builder()
                .services(List.of(
                        DriverInfoResponseDTO.ServicePreferenceDTO.builder()
                                .category("Rides")
                                .preferences(preferenceItems)
                                .build()
                ))
                .build();
    }

    DriverInfoResponseDTO getDriverInfoFromList() {

        return DriverInfoResponseDTO.builder()
                // Basic information
                .driverId("750664199546843136")
                .name("John Doe")
                .mobileNumber("+8801712345678")
                .email("johndoe@example.com")
                .profilePicturePath("/images/drivers/driver_001.jpg")
                .accountStatus(AccountStatus.ACTIVE)
                .availabilityStatus(AvailabilityStatus.ONLINE)
                .registrationStatus(RegistrationStatus.VERIFIED)
                .rating(4.8)
                .totalRide("152")

                // Extended information
                .countryCode("BD")
                .cityCode("DHK")
                .cityName("Dhaka")
                .serviceTypeCode("RIDE")
                .serviceTypeName("Ride")
                .licenseRequired(true)
                .referralCode("REF123")
                .usedReferralCode("REF999")
                .suspensionStatus(SuspensionStatus.UNSUSPENDED)
                .subscriptionStatus(SubscriptionStatus.ACTIVE)
                .primaryLoginMethod(PrimaryLoginMethod.MOBILE)
                .socialAuthProvider(SocialAuthProvider.FACEBOOK)
                .socialId("fb_1234567890")

                // Admin-only information
                .createdAt(Instant.parse("2025-10-01T10:00:00Z"))
                .updatedAt(Instant.parse("2025-10-20T15:30:00Z"))
                .roles(new String[]{"ADMIN", "DRIVER"})

                // Account status details
                .accountStatusDetails(
                        DriverAccountStatusResponse.builder()
                                .accountStatus(DriverAccountStatus.ACTIVE)
                                .registrationDTO(
                                        DriverRegistrationDTO.builder()
                                                .registrationId("reg_001")
                                                .driverId("driver_001")
                                                .currentStep(3)
                                                .registrationSteps(Set.of(
                                                        RegistrationStepDTO.builder()
                                                                .stepId("step_1")
                                                                .stepName("Upload ID")
                                                                .stepOrder(1)
                                                                .isCompleted(true)
                                                                .completedAt(Instant.parse("2025-10-01T10:05:00Z"))
                                                                .build(),
                                                        RegistrationStepDTO.builder()
                                                                .stepId("step_2")
                                                                .stepName("Upload Vehicle Docs")
                                                                .stepOrder(2)
                                                                .isCompleted(true)
                                                                .completedAt(Instant.parse("2025-10-02T12:15:00Z"))
                                                                .build(),
                                                        RegistrationStepDTO.builder()
                                                                .stepId("step_3")
                                                                .stepName("Background Check")
                                                                .stepOrder(3)
                                                                .isCompleted(false)
                                                                .completedAt(null)
                                                                .build()
                                                ))
                                                .build()
                                )
                                .build()
                )

                // Preferred destinations
                .preferredDestinations(
                        DriverPreferredDestinationDTO.builder()
                                .driverId("driver_001")
                                .latitude(23.7805)
                                .longitude(90.4202)
                                .city("Dhaka")
                                .state("Dhaka Division")
                                .country("Bangladesh")
                                .priority(1)
                                .groupName("Uttara Route")
                                .displayName("Uttara Sector 11")
                                .geocodeName("Uttara 11")
                                .formattedAddress("Uttara 11, Dhaka, Bangladesh")
                                .streetName("Road 13")
                                .postalCode("1230")
                                .build()
                )

                // Assigned vehicle
                .assignedVehicle(
                        VehicleDTO.builder()
                                .serviceType(ServiceType.CAR)
                                .serviceOption(ServiceOption.ECONOMY)
                                .name("Toyota Axio")
                                .model("Axio X")
                                .brand("Toyota")
                                .year(2018)
                                .color("White")
                                .numberPlate("DHA-12-3456")
                                .build()
                )


                // ==========PREFERENCES==========
                .preferences(
                        DriverInfoResponseDTO.DriverPreferencesDTO.builder()
                                .services(List.of(
                                        DriverInfoResponseDTO.ServicePreferenceDTO.builder()
                                                .category("Rides")
                                                .preferences(List.of(
                                                        DriverInfoResponseDTO.PreferenceItemDTO.builder()
                                                                .name("Economic")
                                                                .build(),
                                                        DriverInfoResponseDTO.PreferenceItemDTO.builder()
                                                                .name("Forward Dispatch")
                                                                .build()
                                                ))
                                                .build()
                                ))
                                .build()
                )
                // =========================================

                .build();
    }
}
