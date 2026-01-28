package com.technonext.tripfinder.service.integration.impl;

import com.technonext.tripfinder.enam.EventType;
import com.technonext.tripfinder.enam.ServiceCategory;
import com.technonext.tripfinder.enam.ServiceOption;
import com.technonext.tripfinder.enam.ServiceType;
import com.technonext.tripfinder.model.dto.request.NearbyParticipantRequestDTO;
import com.technonext.tripfinder.model.dto.response.ApiResponse;
import com.technonext.tripfinder.model.dto.response.ParticipantResponseDTO;
import com.technonext.tripfinder.service.integration.NearbyParticipantService;
import com.technonext.tripfinder.utils.WebClientUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class NearbyParticipantServiceImpl implements NearbyParticipantService {

    private final WebClientUtils webClientUtils;

    @Override
    public ApiResponse<List<ParticipantResponseDTO>> findNearbyDrivers(NearbyParticipantRequestDTO request , String token) {
        Map<String, String> queryParams;
        if(request.getServiceOption() != null){
                 queryParams = Map.of(
                        "source", request.getSource(),
                        "latitude", String.valueOf(request.getLatitude()),
                        "longitude", String.valueOf(request.getLongitude()),
                        "service_type", request.getServiceType().name(),
                        "service_option", request.getServiceOption().name(),
                        "event_type", request.getEventType().name(),
                        "radius", String.valueOf(request.getRadius())
                );
        }else {
                queryParams = Map.of(
                        "source", request.getSource(),
                        "latitude", String.valueOf(request.getLatitude()),
                        "longitude", String.valueOf(request.getLongitude()),
                        "service_type", request.getServiceType().name(),
                        "event_type", request.getEventType().name(),
                        "radius", String.valueOf(request.getRadius())
                );
        }


        return webClientUtils.request(
                "location-service",
                "nearby-driver",
                null,
                queryParams,
                null,
                HttpMethod.GET,
                new ParameterizedTypeReference<>() {},
                token,
                null
        );
    }

    @Override
    public List<ParticipantResponseDTO> findNearbyServices(NearbyParticipantRequestDTO request , Integer inc) {
        if (inc != null && inc == 1) {
            return getDummyParticipants().subList(0, 1);
        }
        if (inc != null && inc == 3) {
            return getDummyParticipants().subList(3, 5);
        }
        if (inc != null && inc == 5) {
            return getDummyParticipants().subList(6, 8);
        }
        return new ArrayList<>();
    }

    public static List<ParticipantResponseDTO> getDummyParticipants() {
        List<ParticipantResponseDTO> participants = new ArrayList<>();

        participants.add(buildParticipant("750664199546843136", ServiceType.CAR, ServiceOption.ECONOMY, ServiceCategory.RIDE));       // Moto
        participants.add(buildParticipant("750943320356339712", ServiceType.CAR, ServiceOption.PRIME, ServiceCategory.RIDE));   // Moto Saver
        participants.add(buildParticipant("750970956465426432", ServiceType.CAR, ServiceOption.PRIME, ServiceCategory.RIDE));        // MotoX
        participants.add(buildParticipant("750972225551020032", ServiceType.CNG, ServiceOption.ECONOMY, ServiceCategory.RIDE));       // CNG
        participants.add(buildParticipant("751008862720745472", ServiceType.CAR, ServiceOption.ECONOMY, ServiceCategory.RIDE)); // UberX
        participants.add(buildParticipant("751021815100776448", ServiceType.CAR, ServiceOption.PRIME, ServiceCategory.RIDE));   // Premier

        return participants;
    }


    private static ParticipantResponseDTO buildParticipant(String id,
                                                           ServiceType serviceType,
                                                           ServiceOption serviceOption,
                                                           ServiceCategory category) {
        ParticipantResponseDTO participant = new ParticipantResponseDTO();
        participant.setParticipantId(id);
        participant.setTimestamp("2025-06-23T12:34:56Z");
        participant.setEvent("LOCATION_UPDATE");
        participant.setEventType(EventType.ONLINE);
        participant.setSource("GPS");

        participant.setServiceType(serviceType);
        participant.setServiceOption(serviceOption);
        participant.setServiceCategory(category);

        ParticipantResponseDTO.Location location = new ParticipantResponseDTO.Location();
        location.setLatitude(randomDouble(23.7000, 23.9000));
        location.setLongitude(randomDouble(90.3000, 90.5000));
        location.setSpeed(randomSpeed());
        location.setDirection(ThreadLocalRandom.current().nextInt(0, 360));
        location.setAltitude(ThreadLocalRandom.current().nextDouble(0, 100));
        location.setH3Index("8928308280fffff");

        participant.setLocation(location);

        return participant;
    }


    private static double randomDouble(double min, double max) {
        return ThreadLocalRandom.current().nextDouble(min, max);
    }

    private static String randomSpeed() {
        return String.format("%.2f", ThreadLocalRandom.current().nextDouble(0, 60)) + " km/h";
    }

    private static ServiceType randomServiceType() {
        ServiceType[] types = ServiceType.values();
        return types[ThreadLocalRandom.current().nextInt(types.length)];
    }

    private static ServiceOption randomServiceOption() {
        ServiceOption[] options = ServiceOption.values();
        return options[ThreadLocalRandom.current().nextInt(options.length)];
    }

    private static ServiceCategory randomServiceCategory() {
        ServiceCategory[] categories = ServiceCategory.values();
        return categories[ThreadLocalRandom.current().nextInt(categories.length)];
    }

}
