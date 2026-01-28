package com.technonext.tripfinder.mapper;

import com.technonext.tripfinder.enam.TripStatus;
import com.technonext.tripfinder.model.entity.*;

import java.util.ArrayList;
import java.util.List;

public class TripTrackerConverter {

    public static TripTracker toEntity(String tripRequestId, String participantId, String driverId, String tripId, TripRequest tripRequest, TripStatus status, DriverLocation driverLocation) {

        TripTracker entity = TripTracker.builder()
                .tripId(tripId)
                .tripRequestId(tripRequestId)
                .tripSearchId(tripRequest.getTripSearchId())
                .userId(participantId)
                .userName(tripRequest.getUserName())
                .pairedDriverId(driverId)
                .pairedDriverName(driverLocation.getDriverName())
                .status(status)
                .preferences(tripRequest.getPreferences())
                .tags(tripRequest.getTripDetails().getTag())
                .isChangedLocation(false)
                .vehicleName(driverLocation.getAssignedVehicle().getVehicleName())
                .vehicleBrand(driverLocation.getAssignedVehicle().getVehicleBrand())
                .vehicleModel(driverLocation.getAssignedVehicle().getVehicleModel())
                .vehicleColor(driverLocation.getAssignedVehicle().getVehicleColor())
                .vehicleYear(driverLocation.getAssignedVehicle().getVehicleYear())
                .numberPlate(driverLocation.getAssignedVehicle().getNumberPlate())
                .build();

        if(tripRequest.getTripDetails().getService() != null){
            TripTracker.ServiceDetailsSearch service = TripTracker.ServiceDetailsSearch.builder()
                    .serviceType(tripRequest.getTripDetails().getService().getServiceType())
                    .serviceOption(tripRequest.getTripDetails().getService().getServiceOption())
                    .bookingType(tripRequest.getTripDetails().getService().getBookingType())
                    .serviceCategory(tripRequest.getTripDetails().getService().getServiceCategory())
                    .tripType(tripRequest.getTripDetails().getService().getTripType())
                    .scheduleType(tripRequest.getTripDetails().getService().getScheduleType())
                    .build();
            entity.setService(service);
        }

        if(tripRequest.getTripDetails().getEta() != null) {
            TripTracker.ETA etaEntity = TripTracker.ETA.builder()
                    .timeUnit(tripRequest.getTripDetails().getEta().getTimeUnit())
                    .distanceUnit(tripRequest.getTripDetails().getEta().getDistanceUnit())
                    .pickUpEta(tripRequest.getTripDetails().getEta().getPickUpEta())
                    .dropOffEta(tripRequest.getTripDetails().getEta().getDropOffEta())
                    .pickUpDistance(tripRequest.getTripDetails().getEta().getPickUpDistance())
                    .dropOffDistance(tripRequest.getTripDetails().getEta().getDropOffDistance())
                    .dropOffDistanceKm(tripRequest.getTripDetails().getEta().getDropOffDistanceKm())
                    .routeSegments(tripRequest.getTripDetails().getEta().getRouteSegments())
                    .build();

            entity.setEta(etaEntity);
        }

        // Convert Fare
        if (tripRequest.getTripDetails().getFare() != null) {
            TripTracker.Fare fareEntity = TripTracker.Fare.builder()
                    .actualSuggestedFare(tripRequest.getTripDetails().getFare().getActualSuggestedFare())
                    .suggestedFare(tripRequest.getTripDetails().getFare().getSuggestedFare())
                    .finalAgreedFare(tripRequest.getTripDetails().getFare().getFinalAgreedFare())
                    .maxFare(tripRequest.getTripDetails().getFare().getMaxFare())
                    .minFare(tripRequest.getTripDetails().getFare().getMinFare())
                    .increaseSteps(tripRequest.getTripDetails().getFare().getIncreaseSteps())
                    .decreaseSteps(tripRequest.getTripDetails().getFare().getDecreaseSteps())
                    .currency(tripRequest.getTripDetails().getFare().getCurrency())
                    .build();

            entity.setFare(fareEntity);
        }

        // Convert Bidding
        if (tripRequest.getTripDetails().getBidding() != null) {
            TripTracker.Bidding biddingEntity = TripTracker.Bidding.builder()
                    .biddingAllowed(tripRequest.getTripDetails().getBidding().getBiddingAllowed())
                    .build();
            entity.setBidding(biddingEntity);
        }

        // Store promo campaign ID if available
        if (tripRequest.getTripDetails().getPromo() != null ) {
            TripTracker.Promo promoEntity = TripTracker.Promo.builder()
                    .isChangedPromo(tripRequest.getTripDetails().getPromo().getIsChangedPromo())
                    .suggestedPromoCampId(tripRequest.getTripDetails().getPromo().getSuggestedPromoCampId())
                    .suggestedPromoCode(tripRequest.getTripDetails().getPromo().getSuggestedPromoCode())
                    .appliedPromoCampId(tripRequest.getTripDetails().getPromo().getAppliedPromoCampId())
                    .appliedPromoCode(tripRequest.getTripDetails().getPromo().getAppliedPromoCode())
                    .build();
            if(tripRequest.getTripDetails().getPromo().getAvailablePromoRule() != null){
                promoEntity.setAvailablePromoRule(tripRequest.getTripDetails().getPromo().getAvailablePromoRule());
            }
            entity.setPromo(promoEntity);
        }

        if(driverLocation != null) {
            entity.setDriverCurrentLat(driverLocation.getLatitude());
            entity.setDriverCurrentLng(driverLocation.getLongitude());
        }

        if(tripRequest.getLocations() != null && !tripRequest.getLocations().isEmpty()) {
            List<TripTrackerLocation> tripTrackerLocations = new ArrayList<>();
            for (TripRequestLocation location : tripRequest.getLocations()) {
                TripTrackerLocation tripTrackerLocation = TripTrackerLocation.builder()
                        .locationType(location.getLocationType())
                        .latitude(location.getLatitude())
                        .longitude(location.getLongitude())
                        .address(location.getAddress())
                        .geocodeName(location.getGeocodeName())
                        .category(location.getCategory())
                        .source(location.getSource())
                        .accuracy(location.getAccuracy())
                        .placeId(location.getPlaceId())
                        .stoppageOrder(location.getStoppageOrder())
                        .active(true)
                        .completed(false)
                        .tripTracker(entity) // Set the relationship
                        .build();
                tripTrackerLocations.add(tripTrackerLocation);
            }
            entity.setLocations(tripTrackerLocations);
        }

        return entity;
    }
}
