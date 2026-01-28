package com.technonext.tripfinder.service.internal.impl;

import com.technonext.tripfinder.enam.*;
import com.technonext.tripfinder.exception.NotFoundException;
import com.technonext.tripfinder.exception.SuggestionServiceProcessException;
import com.technonext.tripfinder.model.dto.request.SuggestionTypeOptionRequestDTO;
import com.technonext.tripfinder.model.dto.response.ApiResponse;
import com.technonext.tripfinder.model.dto.response.ServiceConfigurationResponseDTO;
import com.technonext.tripfinder.model.dto.response.SuggestedServiceTypeOptionNameDTO;
import com.technonext.tripfinder.model.dto.response.TypeOptionDTO;
import com.technonext.tripfinder.model.entity.SuggestedService;
import com.technonext.tripfinder.model.entity.SuggestedServiceMapping;
import com.technonext.tripfinder.repository.SuggestedServiceMappingRepository;
import com.technonext.tripfinder.repository.SuggestedServiceRepository;
import com.technonext.tripfinder.security.util.SecurityUtils;
import com.technonext.tripfinder.service.internal.SuggestedServiceMappingService;
import com.technonext.tripfinder.utils.WebClientUtils;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

import static com.technonext.tripfinder.constants.Constant.*;
import static com.technonext.tripfinder.constants.status_dictionary.SuggestionStatusDictionary.*;

@Service
@RequiredArgsConstructor
public class SuggestedServiceMappingServiceImpl implements SuggestedServiceMappingService {

    private final SuggestedServiceMappingRepository suggestedServiceMappingRepository;
    private final WebClientUtils webClientUtils;
    private final SuggestedServiceRepository suggestedServiceRepository;
    private final SecurityUtils securityUtils;

    @Override
    public List<SuggestedServiceTypeOptionNameDTO> getSuggestedServiceTypeOptionName(TripType tripType,
                                                                                     BookingType bookingType,
                                                                                     ServiceCategory serviceCategory,
                                                                                     ScheduleType scheduleType) {
        return suggestedServiceMappingRepository.findByTripType(tripType, bookingType, serviceCategory, scheduleType);
    }

    @Override
    public List<TypeOptionDTO> getServiceTypeOption() {
        ParameterizedTypeReference<ApiResponse<List<TypeOptionDTO>>> typeRef = new ParameterizedTypeReference<>() {
        };
        return webClientUtils.request(
                LOCATION_SERVICE, ENDPOINT_SERVICE_TYPE_OPTION, null, null, null,
                HttpMethod.GET, typeRef, securityUtils.getCurrentAccessTokenWithBearerPrefix(), null).getData();

    }

    @Override
    public SuggestedServiceMapping createSuggestion(SuggestionTypeOptionRequestDTO dto) {
        SuggestedService suggestedService = suggestedServiceRepository
                .findById(dto.getSuggestedServiceId()).orElseThrow(() ->
                        new EntityNotFoundException(NOT_FOUND));
        SuggestedServiceMapping suggestedServiceMapping = new SuggestedServiceMapping();
        suggestedServiceMapping.setServiceType(dto.getServiceType() != null ? dto.getServiceType() : null);
        suggestedServiceMapping.setServiceOption(dto.getServiceOption() != null ? dto.getServiceOption() : null);
        suggestedServiceMapping.setTripType(dto.getTripType() != null ? dto.getTripType() : null);
        suggestedServiceMapping.setBookingType(dto.getBookingType() != null ? dto.getBookingType() : null);
        suggestedServiceMapping.setScheduleType(dto.getScheduleType() != null ? dto.getScheduleType() : null);
        suggestedServiceMapping.setServiceCategory(dto.getServiceCategory() != null ? dto.getServiceCategory() : null);
        suggestedServiceMapping.setSuggestedService(suggestedService);
        suggestedServiceMapping.setDisplayName(dto.getDisplayName() != null ? dto.getDisplayName() : null);
        suggestedServiceMapping.setDescription(dto.getDescription() != null ? dto.getDescription() : null);
        suggestedServiceMapping.setIsStoAdminBoosted(dto.isAdminBoosted());
        return suggestedServiceMappingRepository.save(suggestedServiceMapping);
    }

    @Override
    public List<ServiceConfigurationResponseDTO> getServiceConfigurations(Boolean isServiceTypeOnly) {
        if (isServiceTypeOnly == null) {
            return suggestedServiceMappingRepository.getServiceConfigurationsOrderedByBothStAndStoAdminBoost();
        } else if (isServiceTypeOnly) {
            return suggestedServiceMappingRepository.getServiceConfigurationsOrderedByStAdminBoost();
        } else {
            return suggestedServiceMappingRepository.getServiceConfigurationsOrderedByStoAdminBoost();
        }
    }

    @Override
    @Transactional
    public void updateAdminBoostedFlag(
            ServiceType serviceType,
            ServiceOption serviceOption,
            Boolean isAdminBoosted) {
        if (serviceOption == null) {
            updateServiceTypeAdminBoostedFlag(serviceType, isAdminBoosted);
        } else {
            updateServiceTypeOptionAdminBoostedFlag(serviceType, serviceOption, isAdminBoosted);
        }
    }


    public void updateServiceTypeAdminBoostedFlag(ServiceType serviceType, Boolean isAdminBoosted) {
        suggestedServiceMappingRepository.resetAllServiceTypeAdminBoostedFlags();

        List<SuggestedServiceMapping> mappings = suggestedServiceMappingRepository
                .findAllByServiceType(serviceType);

        if (mappings.isEmpty()) {
            throw new SuggestionServiceProcessException(
                    NO_MAPPING_FOUND_FOR_SERVICE_TYPE_ERROR.getStatusCode(),
                    NO_MAPPING_FOUND_FOR_SERVICE_TYPE_ERROR.getMessage() + serviceType);
        }

        for (SuggestedServiceMapping mapping : mappings) {
            mapping.setIsStAdminBoosted(isAdminBoosted);
        }
    }


    public void updateServiceTypeOptionAdminBoostedFlag(
            ServiceType serviceType,
            ServiceOption serviceOption,
            Boolean isAdminBoosted) {
        suggestedServiceMappingRepository.resetAllStoAdminBoostedFlags();

        List<SuggestedServiceMapping> mappings = suggestedServiceMappingRepository
                .findAllByServiceTypeAndServiceOption(serviceType, serviceOption);

        if (mappings.isEmpty()) {
            throw new SuggestionServiceProcessException(
                    NO_MAPPING_FOUND_FOR_SERVICE_TYPE_ERROR.getStatusCode(),
                    NO_MAPPING_FOUND_FOR_SERVICE_TYPE_ERROR.getMessage() + serviceType);
        }
        for (SuggestedServiceMapping mapping : mappings) {
            mapping.setIsStoAdminBoosted(isAdminBoosted);
        }
    }

    @Override
    public List<SuggestedServiceMapping> search(
            List<ServiceType> serviceTypeList,
            List<ServiceOption> serviceOptionList,
            List<BookingType> bookingTypeList,
            List<ScheduleType> scheduleTypeList,
            List<ServiceCategory> serviceCategoryList,
            List<TripType> tripTypeList) {

        return suggestedServiceMappingRepository.search(
                serviceTypeList,
                serviceOptionList,
                bookingTypeList,
                scheduleTypeList,
                serviceCategoryList,
                tripTypeList
        );

    }

    @Override
    public Long delete(ServiceType serviceType, ServiceOption serviceOption,
                       BookingType bookingType, ScheduleType scheduleType,
                       ServiceCategory serviceCategory, TripType tripType) {

        if (serviceType == null && serviceOption == null && bookingType == null
                && scheduleType == null && serviceCategory == null && tripType == null) {
            throw new NotFoundException(
                    MINIMUM_FILTER_FOR_DELETE_ERROR.getStatusCode(),
                    MINIMUM_FILTER_FOR_DELETE_ERROR.getMessage());
        }

        Long matchCount = suggestedServiceMappingRepository.countSearch(
                serviceType != null ? Collections.singletonList(serviceType) : null,
                serviceOption != null ? Collections.singletonList(serviceOption) : null,
                bookingType != null ? Collections.singletonList(bookingType) : null,
                scheduleType != null ? Collections.singletonList(scheduleType) : null,
                serviceCategory != null ? Collections.singletonList(serviceCategory) : null,
                tripType != null ? Collections.singletonList(tripType) : null
        );

        if (matchCount == 0) {
            throw new NotFoundException(
                    NO_MAPPING_FOUND_FOR_DELETE_ERROR.getStatusCode(),
                    NO_MAPPING_FOUND_FOR_DELETE_ERROR.getMessage());
        }

        suggestedServiceMappingRepository.deleteMatchedSuggestedServiceMapping(
                serviceType,
                serviceOption,
                bookingType,
                scheduleType,
                serviceCategory,
                tripType
        );

        return matchCount;
    }

}
