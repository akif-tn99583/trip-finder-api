package com.technonext.tripfinder.mapper;

import com.technonext.tripfinder.enam.LocationType;
import com.technonext.tripfinder.model.dto.LocationDTO;
import com.technonext.tripfinder.model.dto.request.FareDTO;
import com.technonext.tripfinder.model.dto.request.ServiceCriteriaDTO;
import com.technonext.tripfinder.model.dto.request.TripRequestDTO;
import com.technonext.tripfinder.model.entity.TripRequest;
import com.technonext.tripfinder.model.entity.TripRequestLocation;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class TripRequestDtoConverter {
        /**
         * Convert TripRequest entity to TripRequestDTO
         */
        public static TripRequestDTO toDTO(TripRequest entity) {

            if (entity == null) return null;

            Map<LocationType, TripRequestLocation> locationMap = entity.getLocations().stream()
                    .filter(l -> !LocationType.STOPPAGE.equals(l.getLocationType()))
                    .collect(Collectors.toMap(
                            l -> LocationType.valueOf(l.getLocationType().name()),
                            l -> l
                    ));
            TripRequestLocation sourceLocation = locationMap.get(LocationType.SOURCE_LOCATION);
            TripRequestLocation pickup = locationMap.get(LocationType.PICKUP);
            TripRequestLocation drop = locationMap.get(LocationType.DROP);
            TripRequestLocation destination = locationMap.get(LocationType.DESTINATION);
            List<TripRequestLocation> stoppage = entity.getLocations().stream().filter(l -> LocationType.STOPPAGE.equals(l.getLocationType())).toList();

            LocationDTO sourceLocationDTO = convertLocation(sourceLocation);
            LocationDTO pickupDTO = convertLocation(pickup);
            LocationDTO dropDTO = convertLocation(drop);
            LocationDTO destinationDTO = convertLocation(destination);
            List<LocationDTO> stoppageDTOs =
                    Optional.of(stoppage)
                            .orElse(Collections.emptyList())
                            .stream()
                            .map(TripRequestDtoConverter::convertLocation)
                            .toList();


            return TripRequestDTO.builder()
                    .userId(entity.getUserId())
                    .clientTripRequestId(entity.getClientTripRequestId())
                    .tripSearchId(entity.getTripSearchId())
                    .suggestedServiceId(entity.getSuggestedServiceId())
                    .suggestedServiceName(entity.getSuggestedServiceName())
                    .autoAccept(entity.getAutoAccept())
                    .sourceLocation(sourceLocationDTO)
                    .pickup(pickupDTO)
                    .drop(dropDTO)
                    .destination(destinationDTO)
                    .stoppages(stoppageDTOs)
                    .tripDetails(
                            TripRequestDTO.TripDetails.builder()
                                    .service(convertService(entity))
                                    .seatCapacity(entity.getTripDetails().getSeatCapacity())
                                    .displayName(entity.getTripDetails().getDisplayName())
                                    .description(entity.getTripDetails().getDescription())
                                    .tag(Optional.ofNullable(entity.getTripDetails().getTag())
                                            .map(List::of)
                                            .orElse(Collections.emptyList()))
                                    .eta(convertETA(entity))
                                    .fare(convertFare(entity))   // fill only if needed
                                    .bidding(convertBidding(entity))
                                    .promo(convertPromo(entity))
                                    .build()
                    )
                    .build();
        }

        // ------------------------
        // NESTED OBJECT CONVERTERS
        // ------------------------

        public static LocationDTO convertLocation(TripRequestLocation l) {
            if (l == null) return null;
            return LocationDTO.builder()
                    .latitude(l.getLatitude())
                    .longitude(l.getLongitude())
                    .address(l.getAddress())
                    .geocodeName(l.getGeocodeName())
                    .category(l.getCategory())
                    .source(l.getSource())
                    .accuracy(l.getAccuracy())
                    .placeId(l.getPlaceId())
                    .stoppageOrder(l.getStoppageOrder())
                    .build();
        }

        private static ServiceCriteriaDTO convertService(TripRequest entity) {
            if (entity.getTripDetails().getService() == null) return null;
            var s = entity.getTripDetails().getService();

            return ServiceCriteriaDTO.builder()
                    .serviceType(s.getServiceType())
                    .serviceOption(s.getServiceOption())
                    .bookingType(s.getBookingType())
                    .serviceCategory(s.getServiceCategory())
                    .tripType(s.getTripType())
                    .scheduleType(s.getScheduleType())
                    .build();
        }

        private static TripRequestDTO.ETA convertETA(TripRequest entity) {
            if (entity.getTripDetails().getEta() == null) return null;

            var eta = entity.getTripDetails().getEta();

            return TripRequestDTO.ETA.builder()
                    .timeUnit(eta.getTimeUnit())
                    .distanceUnit(eta.getDistanceUnit())
                    .pickUpEta(eta.getPickUpEta())
                    .dropOffEta(eta.getDropOffEta())
                    .pickUpDistance(eta.getPickUpDistance())
                    .dropOffDistance(eta.getDropOffDistance())
                    .dropOffDistanceKm(eta.getDropOffDistanceKm())
                    .routeSegments(null) // fill if you map route segments DTO
                    .build();
        }

        private static TripRequestDTO.Bidding convertBidding(TripRequest entity) {
            if (entity.getTripDetails().getBidding() == null) return null;

            return TripRequestDTO.Bidding.builder()
                    .biddingAllowed(entity.getTripDetails().getBidding().getBiddingAllowed())
                    .build();
        }

        private static TripRequestDTO.Promo convertPromo(TripRequest entity) {
            if (entity.getTripDetails().getPromo() == null) return null;

            var p = entity.getTripDetails().getPromo();

            return TripRequestDTO.Promo.builder()
                    .isChanged(p.getIsChangedPromo())
                    .suggestedPromoCampId(p.getSuggestedPromoCampId())
                    .suggestedPromoCode(p.getSuggestedPromoCode())
                    .appliedPromoCampId(p.getAppliedPromoCampId())
                    .appliedPromoCode(p.getAppliedPromoCode())
                    .availablePromoRule(p.getAvailablePromoRule())
                    .build();
        }

        private static FareDTO convertFare(TripRequest entity) {
            return FareDTO.builder()
                    .actualSuggestedFare(entity.getTripDetails().getFare().getActualSuggestedFare())
                    .suggestedFare(entity.getTripDetails().getFare().getSuggestedFare())
                    .offeredFare(entity.getTripDetails().getFare().getOfferedFare())
                    .maxFare(entity.getTripDetails().getFare().getMaxFare())
                    .minFare(entity.getTripDetails().getFare().getMinFare())
                    .increaseSteps(entity.getTripDetails().getFare().getIncreaseSteps())
                    .decreaseSteps(entity.getTripDetails().getFare().getDecreaseSteps())
                    .currency(entity.getTripDetails().getFare().getCurrency())
                    .build();
        }

    }