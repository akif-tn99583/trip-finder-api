package com.technonext.tripfinder.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.technonext.tripfinder.model.entity.TripConfiguration;
import com.technonext.tripfinder.repository.TripConfigurationRepository;
import com.technonext.tripfinder.service.internal.impl.TripConfigurationServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import static com.technonext.tripfinder.constants.Constant.TRIP_CONFIGURATION_INSERTION_FAILED_FROM_JSON;
import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Random;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TripConfigurationServiceImplTest {

    @Mock
    private TripConfigurationRepository tripConfigurationRepository;

    @InjectMocks
    private TripConfigurationServiceImpl tripConfigurationService;
    @Spy
    private ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void testCreateNestedTripConfigurations_SavesCorrectStructure() {
        // Given
        String json = """
                {
                    "bodyrent": {
                        "ride": {
                            "car": {
                                "economy": {
                                    "multiplier": 1.8,
                                    "minimum_hours": 4
                                },
                                "prime": {
                                    "multiplier": 2.2,
                                    "minimum_hours": 4
                                }
                            }
                        }
                    }
                }
                """;

        MultipartFile mockJsonFile = new MockMultipartFile("file", "trip-config.json",
                "application/json", json.getBytes(StandardCharsets.UTF_8));

        // When
        when(tripConfigurationRepository.save(any(TripConfiguration.class)))
                .thenAnswer(invocation -> {
                    TripConfiguration config = invocation.getArgument(0);
                    config.setId(new Random().nextLong());
                    return config;
                });

        tripConfigurationService.createNestedTripConfigurations(mockJsonFile);

        // Then
        ArgumentCaptor<TripConfiguration> captor = ArgumentCaptor.forClass(TripConfiguration.class);
        verify(tripConfigurationRepository, atLeastOnce()).save(captor.capture());

        List<TripConfiguration> savedConfigs = captor.getAllValues();

        // Assert structure
        assertThat(savedConfigs).anyMatch(config ->
                config.getName().equals("bodyrent") &&
                        config.getParent() == null &&
                        config.getPolicy() == null
        );
        assertThat(savedConfigs).anyMatch(config ->
                config.getName().equalsIgnoreCase("economy") &&
                        config.getParent() != null &&
                        config.getPolicy() != null
        );
    }

    @Test
    void testCreateNestedTripConfigurations_EmptyMap_NoSave() {
        // Given
        MultipartFile mockJsonFile = new MockMultipartFile("file", "empty.json",
                "application/json", "{}".getBytes(StandardCharsets.UTF_8));

        // When
        tripConfigurationService.createNestedTripConfigurations(mockJsonFile);

        // Then
        verify(tripConfigurationRepository, never()).save(any());
    }

    @Test
    void testSaveRecursively_WithInvalidLeaf_Ignored() {
        MultipartFile malformedJsonFile = new MockMultipartFile("file", "bad.json",
                "application/json", "{invalid:}".getBytes(StandardCharsets.UTF_8));

        RuntimeException exception = org.junit.jupiter.api.Assertions.assertThrows(
                RuntimeException.class,
                () -> tripConfigurationService.createNestedTripConfigurations(malformedJsonFile)
        );

        assertThat(exception.getMessage()).contains(TRIP_CONFIGURATION_INSERTION_FAILED_FROM_JSON);
        verify(tripConfigurationRepository, never()).save(any());
    }
}
