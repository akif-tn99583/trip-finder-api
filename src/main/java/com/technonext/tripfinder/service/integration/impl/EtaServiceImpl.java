package com.technonext.tripfinder.service.integration.impl;

import com.technonext.tripfinder.enam.*;
import com.technonext.tripfinder.model.dto.LatLng;
import com.technonext.tripfinder.model.dto.request.EtaRequestDTO;
import com.technonext.tripfinder.model.dto.request.EtaSearchRequestDTO;
import com.technonext.tripfinder.model.dto.request.EtaWithPolylineRequestDTO;
import com.technonext.tripfinder.model.dto.request.ServiceCriteriaDTO;
import com.technonext.tripfinder.model.dto.response.*;
import com.technonext.tripfinder.service.integration.EtaService;
import com.technonext.tripfinder.utils.WebClientUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

import static com.technonext.tripfinder.constants.Constant.*;


@Service
@RequiredArgsConstructor
public class EtaServiceImpl implements EtaService {

    private final WebClientUtils webClientUtils;

    @Override
    public EtaSearchResponseDTO calculateSearchEta(EtaSearchRequestDTO request) {

        ParameterizedTypeReference<ApiResponse<EtaSearchResponseDTO>> typeRef = new ParameterizedTypeReference<>() {};

        return webClientUtils.request(
                ETA_SERVICE,
                SEARCH_ETA,
                null,
                null,
                request,
                HttpMethod.POST,
                typeRef,
                null,
                null
        ).getData();

    }

    @Override
    public EtaResponseDTO calculateRequestEta(EtaRequestDTO etaRequestDTO) {

        ParameterizedTypeReference<ApiResponse<EtaResponseDTO>> typeRef = new ParameterizedTypeReference<>() {};

        return webClientUtils.request(
                ETA_SERVICE,
                REQUEST_ETA,
                null,
                null,
                etaRequestDTO,
                HttpMethod.POST,
                typeRef,
                null,
                null
        ).getData();
    }

    @Override
    public EtaWithPolylineResponseDTO calculateEtaWithPolyline(EtaWithPolylineRequestDTO etaRequest) {

        ParameterizedTypeReference<ApiResponse<EtaWithPolylineResponseDTO>> typeRef = new ParameterizedTypeReference<>() {};

        return webClientUtils.request(
                ETA_SERVICE,
                ETA_WITH_POLYLINE,
                null,
                null,
                etaRequest,
                HttpMethod.POST,
                typeRef,
                null,
                null
        ).getData();
    }

    public static EtaSearchResponseDTO getDummyEtaSearchResponse(EtaSearchRequestDTO etaSearchRequestDTO) {
        List<EtaSearchResponseDTO.ETAs> etaServices = new ArrayList<>();

        for (int i = 0; i < etaSearchRequestDTO.getServices().size() ; i++) {
            etaServices.add(buildEtaService(etaSearchRequestDTO.getServices().get(i).getServiceType()  , etaSearchRequestDTO.getServices().get(i).getServiceOption()
                    , etaSearchRequestDTO.getServices().get(i).getBookingType()
                    , etaSearchRequestDTO.getServices().get(i).getServiceCategory()
                    , etaSearchRequestDTO.getServices().get(i).getTripType()
            , etaSearchRequestDTO.getServices().get(i).getScheduleType()));
        }

        return EtaSearchResponseDTO.builder()
                .timeUnit("minutes")
                .distanceUnit("km")
                .sourceToPickupEtaDuration("5")
                .etas(etaServices)
                .build();
    }

    private static EtaSearchResponseDTO.ETAs buildEtaService(ServiceType serviceType, ServiceOption serviceOption ,
                                                             BookingType bookingType, ServiceCategory serviceCategory,
                                                             TripType tripType, ScheduleType scheduleType){

        LatLng letlng = LatLng.builder()
                .latitude(23.8166469)
                .longitude(90.4210130)
                .build();

        return EtaSearchResponseDTO.ETAs.builder()
                .service(ServiceCriteriaDTO.builder()
                        .serviceType(serviceType)
                        .serviceOption(serviceOption)
                        .bookingType(bookingType)
                        .serviceCategory(serviceCategory)
                        .tripType(tripType)
                        .scheduleType(scheduleType)
                        .build())
                .pickUpEta(ThreadLocalRandom.current().nextInt(1, 10))
                .dropOffEta(ThreadLocalRandom.current().nextInt(10, 30)) // Random drop-off ETA between 10 and 30 minutes
                .dropOffDistance(2.5) // Random distance between 1 and 20 km
                .pickUpDistance(0.5) // Added pickUpDistance (random 0.1 to 5 km)
                .faster(new Random().nextBoolean()) // Randomly set faster to true or false
                .dropOffDistanceKm(2.5) // Added dropOffDistance (random 0.1 to 15 km)
                .routeSegments(List.of(RouteSegmentDTO.builder()
                        .startLocation(letlng)
                        .endLocation(letlng)
                        .distanceMeters(20)
                        .build()))
                .build();
    }


    private static String randomEta() {
        long startEpoch = ZonedDateTime.of(2025, 6, 20, 0, 0, 0, 0, ZoneOffset.UTC).toInstant().toEpochMilli();
        long endEpoch = ZonedDateTime.of(2025, 6, 30, 23, 59, 59, 999_000_000, ZoneOffset.UTC).toInstant().toEpochMilli();
        long randomEpoch = ThreadLocalRandom.current().nextLong(startEpoch, endEpoch);
        Instant randomInstant = Instant.ofEpochMilli(randomEpoch);
        return DateTimeFormatter.ISO_INSTANT.format(randomInstant);
    }


    @Override
    public EtaResponseDTO getDummyEtaResponse(EtaRequestDTO etaRequestDTO) {
        List<EtaResponseDTO.PickUpEta> etaServices = new ArrayList<>();

        for (int i = 0; i < etaRequestDTO.getSources().size(); i++) {
            int randomParticipantId = ThreadLocalRandom.current().nextInt(1, 11);
            double randomDistance = ThreadLocalRandom.current().nextDouble();
            int randomTime = ThreadLocalRandom.current().nextInt();

            etaServices.add(EtaResponseDTO.PickUpEta.builder()
                    .participantId(String.valueOf(randomParticipantId))
                    .driverDistanceToPickUp(randomDistance)
                    .driverTimeToPickUp(randomTime)
                    .build());
        }


        return EtaResponseDTO.builder()
                .pickUpEtas(etaServices)
                .build();
    }
    @Override
    public EtaWithPolylineResponseDTO calculateEtaWithPolylineDummy(EtaWithPolylineRequestDTO etaRequest) {
        return generateDummyEtaResponse(etaRequest);
    }

    public EtaWithPolylineResponseDTO generateDummyEtaResponse(EtaWithPolylineRequestDTO request) {

        // Safe: If null, use empty list
        List<EtaWithPolylineRequestDTO.Waypoint> waypoints =
                Optional.ofNullable(request.getWaypoints())
                        .orElse(Collections.emptyList());

        // Sort only when not empty
        waypoints.sort(Comparator.comparingInt(EtaWithPolylineRequestDTO.Waypoint::getWaypointOrder));

        int startOrder =
                waypoints.isEmpty()
                        ? 0
                        : waypoints.get(0).getWaypointOrder();

        int totalRoutes = waypoints.size() + 1;

        List<EtaWithPolylineResponseDTO.Route> routes = new ArrayList<>();

        // Build route points (origin → waypoints… → destination)
        List<EtaWithPolylineResponseDTO.Location> sequence = new ArrayList<>();
        sequence.add(toLocation(request.getOrigin()));

        for (EtaWithPolylineRequestDTO.Waypoint wp : waypoints) {
            sequence.add(toLocation(wp.getStoppage()));
        }

        sequence.add(toLocation(request.getDestination()));

        // Create dynamic routes
        for (int i = 0; i < totalRoutes; i++) {

            EtaWithPolylineResponseDTO.Location start = sequence.get(i);
            EtaWithPolylineResponseDTO.Location end = sequence.get(i + 1);

            routes.add(
                    EtaWithPolylineResponseDTO.Route.builder()
                            .distance(3.0 + i)
                            .duration(5.0 + i)
                            .polyline("dummy-polyline-" + (startOrder + i))
                            .waypointOrder(startOrder + i)
                            .startLocation(start)
                            .endLocation(end)
                            .build()
            );
        }

        return EtaWithPolylineResponseDTO.builder()
                .timeUnit("min")
                .distanceUnit("km")
                .duration(10.0)
                .distance(5.0)
                .startLocation(toLocation(request.getOrigin()))
                .endLocation(toLocation(request.getDestination()))
                .routes(routes)
                .build();
    }

    private EtaWithPolylineResponseDTO.Location toLocation(EtaWithPolylineRequestDTO.Location p) {
        return EtaWithPolylineResponseDTO.Location.builder()
                .latitude(p.getLatitude())
                .longitude(p.getLongitude())
                .build();
    }


}
