package com.technonext.tripfinder.mapper;

import com.technonext.tripfinder.enam.LocationType;
import com.technonext.tripfinder.model.dto.request.TripSearchRequestDTO;
import com.technonext.tripfinder.model.entity.TripSearchLocation;
import com.technonext.tripfinder.model.entity.TripSearchRequest;
import org.springframework.beans.BeanUtils;

import java.util.ArrayList;
import java.util.List;

public class TripSearchRequestConverter {

    public static TripSearchRequest toEntity(TripSearchRequestDTO dto) {
        if (dto == null) return null;

        TripSearchRequest entity = new TripSearchRequest();
        entity.setTripSearchId(dto.getTripSearchId());
        entity.setUserId(dto.getUserId());
        entity.setDescription(dto.getDescription());

        // --------- Locations ----------
        List<TripSearchLocation> locations = new ArrayList<>();
        if (dto.getSourceLocation() != null) {
            TripSearchLocation sourceLocation = new TripSearchLocation();
            sourceLocation.setLocationType(LocationType.SOURCE_LOCATION);
            BeanUtils.copyProperties(dto.getSourceLocation(), sourceLocation);
            sourceLocation.setTripSearchRequest(entity);
            locations.add(sourceLocation);
        }
        if (dto.getPickup() != null) {
            TripSearchLocation pickup = new TripSearchLocation();
            pickup.setLocationType(LocationType.PICKUP);
            BeanUtils.copyProperties(dto.getPickup(), pickup);
            pickup.setTripSearchRequest(entity);
            locations.add(pickup);
        }
        if (dto.getDrop() != null) {
            TripSearchLocation drop = new TripSearchLocation();
            drop.setLocationType(LocationType.DROP);
            BeanUtils.copyProperties(dto.getDrop(), drop);
            drop.setTripSearchRequest(entity);
            locations.add(drop);
        }
        if (dto.getDestination() != null) {
            TripSearchLocation destination = new TripSearchLocation();
            destination.setLocationType(LocationType.DESTINATION);
            BeanUtils.copyProperties(dto.getDestination(), destination);
            destination.setTripSearchRequest(entity);
            locations.add(destination);
        }
        if (dto.getStoppages() != null) {
            List<TripSearchLocation> stoppages = dto.getStoppages().stream().map(locDto -> {
                TripSearchLocation stoppage = new TripSearchLocation();
                stoppage.setLocationType(LocationType.STOPPAGE);
                BeanUtils.copyProperties(locDto, stoppage);
                stoppage.setTripSearchRequest(entity);
                return stoppage;
            }).toList();
            locations.addAll(stoppages);
        }
        entity.setLocations(locations);

        // --------- Trip Details ----------
        if (dto.getTripDetails() != null) {
            TripSearchRequest.TripDetails tripDetails = TripSearchRequest.TripDetails.builder()
                    .passengerType(dto.getTripDetails().getPassengerType())
                    .pickupTime(dto.getTripDetails().getPickupTime())
                    .tripType(dto.getTripDetails().getTripType())
                    .suggestedServiceId(dto.getTripDetails().getSuggestedServiceId())
                    .suggestedServiceName(dto.getTripDetails().getSuggestedServiceName())
                    .serviceCategory(dto.getTripDetails().getServiceCategory())
                    .scheduleType(dto.getTripDetails().getScheduleType())
                    .bookingType(dto.getTripDetails().getBookingType())
                    .build();
            entity.setTripDetails(tripDetails);
        }

        return entity;
    }
}
