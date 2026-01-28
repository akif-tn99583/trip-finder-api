package com.technonext.tripfinder.service.internal;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.technonext.tripfinder.model.dto.request.SuggestedServiceRequestDTO;
import com.technonext.tripfinder.model.dto.response.SuggestedServiceResponseDTO;
import com.technonext.tripfinder.model.entity.SuggestedService;

import java.util.LinkedHashMap;
import java.util.List;

public interface SuggestedServiceService {

    SuggestedService create(SuggestedServiceRequestDTO service);

    SuggestedService update(Integer id, SuggestedServiceRequestDTO request);

    SuggestedService getById(int id);

    List<SuggestedService> getSuggestedServiceByAdminBoostOrder();

    void delete(int id);

    void updateAdminBoostedFlag(String suggestedServiceCode);

    LinkedHashMap<String, Double> getPromotionBySuggestedServiceId(String userId);

    List<SuggestedServiceResponseDTO> getSortedSuggestedServices(
            String userId,
            double lat,
            double lng
    );

}
