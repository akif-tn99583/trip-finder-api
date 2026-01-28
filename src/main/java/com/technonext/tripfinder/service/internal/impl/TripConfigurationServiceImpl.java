package com.technonext.tripfinder.service.internal.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.technonext.tripfinder.constants.status_dictionary.TripTrackerStatusDictionary;
import com.technonext.tripfinder.enam.TripConfigurationType;
import com.technonext.tripfinder.exception.NotFoundException;
import com.technonext.tripfinder.mapper.TripConfigurationConverter;
import com.technonext.tripfinder.mapper.TripConfigurationOptionConverter;
import com.technonext.tripfinder.model.dto.request.TripConfigurationRequestDTO;
import com.technonext.tripfinder.model.dto.response.TripConfigurationOptionDTO;
import com.technonext.tripfinder.model.dto.response.TripConfigurationResponseDTO;
import com.technonext.tripfinder.model.entity.TripConfiguration;
import com.technonext.tripfinder.repository.TripConfigurationRepository;
import com.technonext.tripfinder.service.internal.TripConfigurationService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

import static com.technonext.tripfinder.constants.Constant.TRIP_CONFIGURATION_INSERTION_FAILED_FROM_JSON;
import static com.technonext.tripfinder.constants.Constant.TRIP_CONFIGURATION_NOT_FOUND;

@Service
@RequiredArgsConstructor
public class TripConfigurationServiceImpl implements TripConfigurationService {

    private final TripConfigurationRepository tripConfigurationRepository;
    private final ObjectMapper objectMapper;


    @Override
    public TripConfigurationResponseDTO getTripConfigurationById(Long id) {
        return TripConfigurationConverter.toResponseDto(getTripConfigurationEntity(id));
    }

    private TripConfiguration getTripConfigurationEntity(Long id) {
        return tripConfigurationRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(String.format(TRIP_CONFIGURATION_NOT_FOUND, id)));
    }


    @Override
    public List<TripConfigurationResponseDTO> search(String name) {
        if (name != null) {
            return searchByName(name);
        } else {
            return getAll();
        }
    }

    private List<TripConfigurationResponseDTO> getAll() {
        return tripConfigurationRepository.findAll()
                .stream().map(TripConfigurationConverter::toResponseDto)
                .toList();
    }


    @Override
    public List<TripConfigurationOptionDTO> getTripConfigurationOptions(String name, TripConfigurationType type) {
        Set<String> options = new HashSet<>();
        List<TripConfigurationOptionDTO> optionDTOS = new ArrayList<>();

        parseUniqueOptions(
                type,
                tripConfigurationRepository.findByName(name),
                options,
                optionDTOS
        );

        if (optionDTOS.isEmpty()) {
            throw new NotFoundException(
                    TripTrackerStatusDictionary.TRIP_CONFIGURATION_NOT_FOUND_BY_NAME_AND_TYPE_ERROR.getStatusCode(),
                    TripTrackerStatusDictionary.TRIP_CONFIGURATION_NOT_FOUND_BY_NAME_AND_TYPE_ERROR.getMessage()
            );
        }

        return optionDTOS;
    }

    private void parseUniqueOptions(
            TripConfigurationType type,
            List<TripConfiguration> tripConfigurationList,
            Set<String> options,
            List<TripConfigurationOptionDTO> optionDTOS
    ) {
        if (tripConfigurationList.isEmpty()) {
            return;
        }

        for (TripConfiguration tripConfiguration : tripConfigurationList) {
            boolean isOptionAlreadyExist = options.contains(tripConfiguration.getName());
            if (type.equals(tripConfiguration.getType()) && !isOptionAlreadyExist) {
                options.add(tripConfiguration.getName());
                optionDTOS.add(TripConfigurationOptionConverter.toDto(tripConfiguration));
            }

            parseUniqueOptions(type, tripConfiguration.getChildren(), options, optionDTOS);
        }
    }


    private List<TripConfigurationResponseDTO> searchByName(String name) {
        return tripConfigurationRepository.findByName(name)
                .stream().map(TripConfigurationConverter::toResponseDto)
                .toList();
    }

    @Override
    public List<TripConfigurationResponseDTO> getTripConfigurationRoots() {
        return tripConfigurationRepository
                .findAll()
                .stream()
                .filter(entity -> entity.getParent() == null)
                .map(TripConfigurationConverter::toResponseDto)
                .peek(dto -> dto.setChildren(new ArrayList<>()))
                .toList();
    }

    @Override
    public TripConfigurationResponseDTO createTripConfiguration(TripConfigurationRequestDTO tripConfigurationRequestDTO) {
        return TripConfigurationConverter.toResponseDto(
                tripConfigurationRepository.save(TripConfigurationConverter.toEntity(tripConfigurationRequestDTO))
        );
    }

    @Override
    public void createNestedTripConfigurations(MultipartFile jsonFile) {
        Map<String, Object> configMap = parseJsonFile(jsonFile);

        for (Map.Entry<String, Object> entry : configMap.entrySet()) {
            saveRecursively(entry.getKey(), entry.getValue(), null);
        }
    }

    private Map<String, Object> parseJsonFile(MultipartFile jsonFile) {
        try {
            return objectMapper.readValue(jsonFile.getInputStream(), Map.class);
        } catch (Exception e) {
            throw new RuntimeException(TRIP_CONFIGURATION_INSERTION_FAILED_FROM_JSON);
        }
    }

    private void saveRecursively(String name, Object value, TripConfiguration parent) {
        if (!(value instanceof Map)) {
            return;
        }

        Map<String, Object> mapValue = (Map<String, Object>) value;
        boolean isLeafNode = Set.of("cyclist", "walker", "economy", "prime", "xl", "xl+")
                .stream()
                .anyMatch(name::equalsIgnoreCase);
        if (isLeafNode) {
            TripConfiguration config = new TripConfiguration()
                    .builder()
                    .name(name)
                    .parent(parent)
                    .type(getType(name))
                    .policy(mapValue)
                    .build();
            tripConfigurationRepository.save(config);
        } else {
            TripConfiguration node = new TripConfiguration()
                    .builder()
                    .name(name)
                    .parent(parent)
                    .type(getType(name))
                    .build();
            node = tripConfigurationRepository.save(node);
            for (Map.Entry<String, Object> child : mapValue.entrySet()) {
                saveRecursively(child.getKey(), child.getValue(), node);
            }
        }

    }

    private TripConfigurationType getType(String name) {
        if (Set.of("innercity", "intercity", "fixed")
                .stream()
                .anyMatch(name::equalsIgnoreCase)) {
            return TripConfigurationType.TRIP_TYPE;
        } else if (Set.of("ondemand", "scheduled")
                .stream()
                .anyMatch(name::equalsIgnoreCase)) {
            return TripConfigurationType.SCHEDULE_TYPE;
        } else if (Set.of("oneway", "hourly", "bodyrent", "roundtrip")
                .stream()
                .anyMatch(name::equalsIgnoreCase)) {
            return TripConfigurationType.BOOKING_TYPE;
        } else if (Set.of("delivery", "ride")
                .stream()
                .anyMatch(name::equalsIgnoreCase)) {
            return TripConfigurationType.SERVICE_CATEGORY;
        } else if (Set.of("walker", "bike", "car", "cyclist", "cng", "test")
                .stream()
                .anyMatch(name::equalsIgnoreCase)) {
            return TripConfigurationType.SERVICE_TYPE;
        } else if (Set.of("prime", "economy", "xl+", "xl")
                .stream()
                .anyMatch(name::equalsIgnoreCase)) {
            return TripConfigurationType.SERVICE_OPTION;
        } else {
            return TripConfigurationType.CITY;
        }
    }

    @Override
    public TripConfigurationResponseDTO updateTripConfiguration(Long id, TripConfigurationRequestDTO tripConfigurationRequestDTO) {
        TripConfiguration tripConfiguration = TripConfigurationConverter.toEntity(tripConfigurationRequestDTO);

        TripConfiguration existingTripConfiguration = getTripConfigurationEntity(id);

        existingTripConfiguration.setName(tripConfiguration.getName() == null ?
                existingTripConfiguration.getName() : tripConfiguration.getName());

        existingTripConfiguration.setType(tripConfiguration.getType() == null ?
                existingTripConfiguration.getType() : tripConfiguration.getType());

        existingTripConfiguration.setCode(tripConfiguration.getCode() == null ?
                existingTripConfiguration.getCode() : tripConfiguration.getCode());

        existingTripConfiguration.setParent(tripConfiguration.getParent() == null ?
                existingTripConfiguration.getParent() : tripConfiguration.getParent());

        existingTripConfiguration.setPolicy(tripConfiguration.getPolicy() == null ?
                existingTripConfiguration.getPolicy() : tripConfiguration.getPolicy());

        return TripConfigurationConverter.toResponseDto(tripConfigurationRepository.save(existingTripConfiguration));
    }

    @Override
    public void deleteTripConfiguration(Long id) {
        TripConfiguration existing = getTripConfigurationEntity(id);
        tripConfigurationRepository.delete(existing);
    }
}