package com.technonext.tripfinder.mapper;

import com.technonext.tripfinder.enam.LocationType;
import com.technonext.tripfinder.model.dto.LocationDTO;
import com.technonext.tripfinder.model.dto.request.TripTrackerDTO;
import com.technonext.tripfinder.model.entity.TripTracker;
import com.technonext.tripfinder.model.entity.TripTrackerLocation;
import org.springframework.beans.BeanUtils;

import java.util.ArrayList;
import java.util.List;

public class TripEndKafkaMessageConverter {


    public static TripTrackerDTO toDTO(TripTracker entity) {
        if (entity == null) return null;

        TripTrackerDTO dto = TripTrackerDTO.builder()
                .tripId(entity.getTripId())
                .tripSearchId(entity.getTripSearchId())
                .tripRequestId(entity.getTripRequestId())
                .userId(entity.getUserId())
                .userName(entity.getUserName())
                .pairedDriverId(entity.getPairedDriverId())
                .pairedDriverName(entity.getPairedDriverName())
                .status(entity.getStatus())
                .preferences(entity.getPreferences())
                .tags(entity.getTags())
                .pairedAt(entity.getPairedAt())
                .gotoPickUpAt(entity.getGotoPickUpAt())
                .arrivedAt(entity.getArrivedAt())
                .startedAt(entity.getStartedAt())
                .endAt(entity.getEndedAt())
                .cancelledAt(entity.getCancelledAt())
                .cancelledBy(entity.getCancelledBy())
                .cancelReason(entity.getCancelReason())
                .currentLat(entity.getDriverCurrentLat())
                .currentLng(entity.getDriverCurrentLng())
                .socketMetadata(entity.getSocketMetadata())
                .finalFareBreakdown(entity.getFinalFareBreakdown())
                .vehicleName(entity.getVehicleName())
                .vehicleBrand(entity.getVehicleBrand())
                .vehicleModel(entity.getVehicleModel())
                .vehicleColor(entity.getVehicleColor())
                .vehicleYear(entity.getVehicleYear())
                .numberPlate(entity.getNumberPlate())
                .isChangedLocation(entity.getIsChangedLocation())
                .ratingByDriverToUser(entity.getRatingByDriverToUser())
                .ratingByUserToDriver(entity.getRatingByUserToDriver())
                .ratingValueByDriver(entity.getRatingValueByDriver())
                .ratingValueByUser(entity.getRatingValueByUser())
                .paymentMethod(entity.getPaymentMethod())
                .tripEndResponse(entity.getTripEndResponse())
                .transactionStatus(entity.getTransactionStatus())
                .build();
        if(entity.getLocations() != null) {
            List<LocationDTO> stoppages = new ArrayList<>();
            entity.getLocations()
                    .stream()
                    .filter(TripTrackerLocation::getActive)
                    .forEach(location -> {
                LocationDTO loc = new LocationDTO();
                if(location.getLocationType().name().equalsIgnoreCase(LocationType.SOURCE_LOCATION.name())) {
                    BeanUtils.copyProperties(location, loc);
                    dto.setSourceLocation(loc);
                } else if(location.getLocationType().name().equalsIgnoreCase(LocationType.PICKUP.name())) {
                    BeanUtils.copyProperties(location, loc);
                    dto.setPickup(loc);
                } else if(location.getLocationType().name().equalsIgnoreCase(LocationType.DROP.name())) {
                    BeanUtils.copyProperties(location, loc);
                    dto.setDrop(loc);
                } else if(location.getLocationType().name().equalsIgnoreCase(LocationType.DESTINATION.name())) {
                    BeanUtils.copyProperties(location, loc);
                    dto.setDestination(loc);
                } else if(location.getLocationType().name().equalsIgnoreCase(LocationType.STOPPAGE.name())) {
                    BeanUtils.copyProperties(location, loc);
                    stoppages.add(loc);
                }
            });
            dto.setStoppages(stoppages);
        }

        if(entity.getService() != null) {
            TripTrackerDTO.ServiceDetailsSearch service = new TripTrackerDTO.ServiceDetailsSearch();
            BeanUtils.copyProperties(entity.getService(), service);
            dto.setService(service);
        }
        if(entity.getEta() != null) {
            TripTrackerDTO.ETA eta = new TripTrackerDTO.ETA();
            BeanUtils.copyProperties(entity.getEta(), eta);
            dto.setEta(eta);
        }
        if(entity.getFare() != null) {
            TripTrackerDTO.Fare fare = new TripTrackerDTO.Fare();
            BeanUtils.copyProperties(entity.getFare(), fare);
            dto.setFare(fare);
        }
        if(entity.getBidding() != null) {
            TripTrackerDTO.Bidding bidding = new TripTrackerDTO.Bidding();
            BeanUtils.copyProperties(entity.getBidding(), bidding);
            dto.setBidding(bidding);
        }
        if(entity.getPromo() != null) {
            TripTrackerDTO.Promo promo = new TripTrackerDTO.Promo();
            BeanUtils.copyProperties(entity.getPromo(), promo);
            promo.setAvailablePromoRule(entity.getPromo().getAvailablePromoRule());
            dto.setPromo(promo);
        }

        return dto;
    }

}
