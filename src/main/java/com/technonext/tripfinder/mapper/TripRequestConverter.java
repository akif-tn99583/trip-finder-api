package com.technonext.tripfinder.mapper;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.technonext.tripfinder.enam.LocationType;
import com.technonext.tripfinder.enam.TripRequestStatus;
import com.technonext.tripfinder.model.dto.request.TripRequestDTO;
import com.technonext.tripfinder.model.dto.response.DriverInfoResponseDTO;
import com.technonext.tripfinder.model.dto.response.ParticipantResponseDTO;
import com.technonext.tripfinder.model.dto.response.UserDetailsResponse;
import com.technonext.tripfinder.model.entity.DriverLocation;
import com.technonext.tripfinder.model.entity.TripRequest;
import com.technonext.tripfinder.model.entity.TripRequestLocation;
import com.technonext.tripfinder.utils.DateTimeUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class TripRequestConverter {

    private static final String SPLIT_CHAR = ",";

    public static TripRequest toEntity(TripRequestDTO dto,
                                       List<ParticipantResponseDTO> driverListFromLocationService,
                                       Map<String,DriverInfoResponseDTO> driverInfoMap,
                                       UserDetailsResponse user) {
        if (dto == null) {
            return null;
        }

        TripRequest entity = TripRequest.builder()
                .userId(dto.getUserId())
                .userName(user.getFullName())
                .clientTripRequestId(dto.getClientTripRequestId())
                .tripSearchId(dto.getTripSearchId())
                .suggestedServiceId(dto.getSuggestedServiceId())
                .suggestedServiceName(dto.getSuggestedServiceName())
                .autoAccept(dto.getAutoAccept())
                .requestedAt(DateTimeUtils.createInstantNow())
                .status(TripRequestStatus.REQUESTED)
                .tripDetails(TripRequest.TripDetails.builder()
                        .seatCapacity(dto.getTripDetails().getSeatCapacity())
                        .displayName(dto.getTripDetails().getDisplayName())
                        .description(dto.getTripDetails().getDescription())
                        .build())
                .paymentMethod(dto.getPaymentMethod())
                .build();

        List<TripRequestLocation> locations = new ArrayList<>();
        TripRequest.TripDetails tripDetailsDto = new TripRequest.TripDetails();
        if (dto.getSourceLocation() != null) {
            TripRequestLocation sourceLocation = new TripRequestLocation();
            sourceLocation.setLocationType(LocationType.SOURCE_LOCATION);
            BeanUtils.copyProperties(dto.getSourceLocation(), sourceLocation);
            sourceLocation.setTripRequest(entity);
            locations.add(sourceLocation);
        }
        if (dto.getPickup() != null) {
            TripRequestLocation pickup = new TripRequestLocation();
            pickup.setLocationType(LocationType.PICKUP);
            BeanUtils.copyProperties(dto.getPickup(), pickup);
            pickup.setTripRequest(entity);
            locations.add(pickup);
        }
        if (dto.getDrop() != null) {
            TripRequestLocation drop = new TripRequestLocation();
            drop.setLocationType(LocationType.DROP);
            BeanUtils.copyProperties(dto.getDrop(), drop);
            drop.setTripRequest(entity);
            locations.add(drop);
        }
        if (dto.getDestination() != null) {
            TripRequestLocation destination = new TripRequestLocation();
            destination.setLocationType(LocationType.DESTINATION);
            BeanUtils.copyProperties(dto.getDestination(), destination);
            destination.setTripRequest(entity);
            locations.add(destination);
        }
        if (dto.getStoppages() != null) {
            List<TripRequestLocation> stoppages = dto.getStoppages().stream().map(locDto -> {
                TripRequestLocation stoppage = new TripRequestLocation();
                stoppage.setLocationType(LocationType.STOPPAGE);
                BeanUtils.copyProperties(locDto, stoppage);
                stoppage.setTripRequest(entity);
                return stoppage;
            }).toList();
            locations.addAll(stoppages);
        }
        entity.setLocations(locations);

        TripRequestDTO.TripDetails tripDetails = dto.getTripDetails();

        // Convert tags list to JSON string
        if (tripDetails.getTag() != null && !tripDetails.getTag().isEmpty()) {
            tripDetailsDto.setTag(String.join(SPLIT_CHAR, tripDetails.getTag()));
        }

        if(dto.getPreferences() != null) {
            try {
                ObjectMapper objectMapper = new ObjectMapper();
                entity.setPreferences(objectMapper.writeValueAsString(dto.getPreferences()));
            } catch (JsonProcessingException e) {
                log.error("Error converting route segments to JSON: {}", e.getMessage());
                entity.setPreferences(null);
            }
        }

        if(tripDetails.getService() != null){
            TripRequest.ServiceCriteria service = TripRequest.ServiceCriteria.builder()
                    .serviceType(tripDetails.getService().getServiceType())
                    .serviceOption(tripDetails.getService().getServiceOption())
                    .bookingType(tripDetails.getService().getBookingType())
                    .serviceCategory(tripDetails.getService().getServiceCategory())
                    .tripType(tripDetails.getService().getTripType())
                    .scheduleType(tripDetails.getService().getScheduleType())
                    .build();
            tripDetailsDto.setService(service);
        }

        if(tripDetails.getEta() != null) {
            TripRequest.ETA etaEntity = TripRequest.ETA.builder()
                    .timeUnit(tripDetails.getEta().getTimeUnit())
                    .distanceUnit(tripDetails.getEta().getDistanceUnit())
                    .pickUpEta(tripDetails.getEta().getPickUpEta())
                    .dropOffEta(tripDetails.getEta().getDropOffEta())
                    .pickUpDistance(tripDetails.getEta().getPickUpDistance())
                    .dropOffDistance(tripDetails.getEta().getDropOffDistance())
                    .dropOffDistanceKm(tripDetails.getEta().getDropOffDistanceKm())
                    .build();

            // Convert route segments to JSON string
            if (tripDetails.getEta().getRouteSegments() != null && !tripDetails.getEta().getRouteSegments().isEmpty()) {
                try {
                    ObjectMapper objectMapper = new ObjectMapper();
                    etaEntity.setRouteSegments(objectMapper.writeValueAsString(tripDetails.getEta().getRouteSegments()));
                } catch (JsonProcessingException e) {
                    log.error("Error converting route segments to JSON: {}", e.getMessage());
                    etaEntity.setRouteSegments(null);
                }
            }
            tripDetailsDto.setEta(etaEntity);
        }

        // Convert Fare
        if (tripDetails.getFare() != null) {
            TripRequest.Fare fareEntity = TripRequest.Fare.builder()
                    .actualSuggestedFare(tripDetails.getFare().getActualSuggestedFare())
                    .suggestedFare(tripDetails.getFare().getSuggestedFare())
                    .maxFare(tripDetails.getFare().getMaxFare())
                    .minFare(tripDetails.getFare().getMinFare())
                    .increaseSteps(tripDetails.getFare().getIncreaseSteps())
                    .decreaseSteps(tripDetails.getFare().getDecreaseSteps())
                    .currency(tripDetails.getFare().getCurrency())
                    .build();

            tripDetailsDto.setFare(fareEntity);
        }

        // Convert Bidding
        if (tripDetails.getBidding() != null) {
            TripRequest.Bidding biddingEntity = TripRequest.Bidding.builder()
                    .biddingAllowed(tripDetails.getBidding().getBiddingAllowed())
                    .build();
            tripDetailsDto.setBidding(biddingEntity);
        }

        // Store promo campaign ID if available
        if (tripDetails.getPromo() != null ) {
            TripRequest.Promo promoEntity = TripRequest.Promo.builder()
                    .isChangedPromo(tripDetails.getPromo().getIsChanged())
                    .suggestedPromoCampId(tripDetails.getPromo().getSuggestedPromoCampId())
                    .suggestedPromoCode(tripDetails.getPromo().getSuggestedPromoCode())
                    .appliedPromoCampId(tripDetails.getPromo().getAppliedPromoCampId())
                    .appliedPromoCode(tripDetails.getPromo().getAppliedPromoCode())
                    .build();
            if(tripDetails.getPromo().getAvailablePromoRule() != null){
                promoEntity.setAvailablePromoRule(tripDetails.getPromo().getAvailablePromoRule());
            }
            tripDetailsDto.setPromo(promoEntity);
        }

        if(driverListFromLocationService != null && !driverListFromLocationService.isEmpty()){
            List<DriverLocation> drivers = new ArrayList<>();
            for (ParticipantResponseDTO driverDto : driverListFromLocationService) {
                DriverInfoResponseDTO driverInfoResponseDTO = driverInfoMap.get(driverDto.getParticipantId());
                DriverLocation driver = new DriverLocation();
                driver.setDriverId(driverDto.getParticipantId());
                driver.setDriverName(driverInfoMap.get(driverDto.getParticipantId()).getName());
                driver.setLatitude(driverDto.getLocation().getLatitude());
                driver.setLongitude(driverDto.getLocation().getLongitude());
                driver.setAssignedVehicle(DriverLocation.VehicleDTO.builder()
                                .serviceType(driverInfoResponseDTO.getAssignedVehicle().getServiceType())
                                .serviceOption(driverInfoResponseDTO.getAssignedVehicle().getServiceOption())
                                .vehicleName(driverInfoResponseDTO.getAssignedVehicle().getName())
                                .vehicleModel(driverInfoResponseDTO.getAssignedVehicle().getModel())
                                .vehicleBrand(driverInfoResponseDTO.getAssignedVehicle().getBrand())
                                .vehicleYear(driverInfoResponseDTO.getAssignedVehicle().getYear())
                                .vehicleColor(driverInfoResponseDTO.getAssignedVehicle().getColor())
                                .numberPlate(driverInfoResponseDTO.getAssignedVehicle().getNumberPlate())
                        .build());
                driver.setTripRequest(entity);
                drivers.add(driver);
            }
            entity.setDriversLocation(drivers);
        }
        entity.setTripDetails(tripDetailsDto);
        return entity;
    }
}
