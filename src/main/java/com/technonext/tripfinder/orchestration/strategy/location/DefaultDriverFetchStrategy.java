package com.technonext.tripfinder.orchestration.strategy.location;

import com.technonext.tripfinder.cache.service.TripParticipantStatusCache;
import com.technonext.tripfinder.enam.EventType;
import com.technonext.tripfinder.enam.ServiceOption;
import com.technonext.tripfinder.exception.BusinessValidationException;
import com.technonext.tripfinder.model.dto.LatLng;
import com.technonext.tripfinder.model.dto.LocationDTO;
import com.technonext.tripfinder.model.dto.request.NearbyParticipantRequestDTO;
import com.technonext.tripfinder.model.dto.request.NearbyParticipantRequestDTOV2;
import com.technonext.tripfinder.model.dto.request.TripRequestDTO;
import com.technonext.tripfinder.model.dto.response.ParticipantResponseDTO;
import com.technonext.tripfinder.publishers.impl.NearByParticipantPublisherImpl;
import com.technonext.tripfinder.service.integration.NearbyParticipantService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

import static com.technonext.tripfinder.constants.Constant.DRIVER;
import static com.technonext.tripfinder.constants.status_dictionary.TripTrackerStatusDictionary.FAILED_TO_FETCH_NEARBY_DRIVER_ERROR;

@Slf4j
@Primary
@Component
@RequiredArgsConstructor
public class DefaultDriverFetchStrategy implements DriverFetchStrategy {

    private final NearByParticipantPublisherImpl nearByParticipantPublisher;

    @Value("${tripfinder.service.calculate-on-type-only}")
    private boolean calculateOnTypeOnly;

    @Override
    public void tripRequestPublisherForDriverFetch(TripRequestDTO tripRequest) {
        log.info("Driver fetch requested for tripRequestId={}", tripRequest.getClientTripRequestId());
        ServiceOption serviceOption = tripRequest.getTripDetails().getService().getServiceOption();
        if (calculateOnTypeOnly) {
            log.info("Calculate on type only is enabled. Skipping service option for get driver list.");
            serviceOption = null;
        }

        List<LatLng> latLngs = new ArrayList<>();
        tripRequest.getStoppages().forEach( l ->{
                    LatLng latlng = new LatLng();
                    latlng.setLatitude(l.getLatitude());
                    latlng.setLongitude(l.getLongitude());
                    latLngs.add(latlng);
                });

        NearbyParticipantRequestDTOV2 nearbyRequest = NearbyParticipantRequestDTOV2.builder()
                .tripRequestId(tripRequest.getClientTripRequestId())
                .source(DRIVER)
                .pickUp(LatLng.builder()
                        .latitude(tripRequest.getPickup().getLatitude())
                        .longitude(tripRequest.getPickup().getLongitude())
                        .build())
                .dropOff(LatLng.builder()
                        .latitude(tripRequest.getDrop().getLatitude())
                        .longitude(tripRequest.getDrop().getLongitude())
                        .build())
                .stoppages(latLngs)
                .serviceType(tripRequest.getTripDetails().getService().getServiceType())
                .serviceOption(serviceOption)
                .eventTypes(List.of(EventType.ONLINE, EventType.TRIP))
                .maxParticipants(10)
                .maxTimeSeconds(120)
                .build();
        try {
            nearByParticipantPublisher.publish(tripRequest.getClientTripRequestId(), nearbyRequest);
        } catch (Exception e) {
            log.error("Error in location service call for tripId={}, message={}", tripRequest.getClientTripRequestId(), e.getMessage(), e);
            throw new BusinessValidationException(
                    FAILED_TO_FETCH_NEARBY_DRIVER_ERROR.getStatusCode(),
                    FAILED_TO_FETCH_NEARBY_DRIVER_ERROR.getMessage()
            );
        }
    }

}