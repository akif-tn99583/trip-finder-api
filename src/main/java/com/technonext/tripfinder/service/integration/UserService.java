package com.technonext.tripfinder.service.integration;

import com.technonext.tripfinder.model.dto.response.UserDetailsResponse;
import com.technonext.tripfinder.model.dto.response.UserPreferenceResponseDTO;

import java.util.Map;

public interface UserService {

    UserPreferenceResponseDTO getServicePreferences(Map<String, String> pathVariables, Map<String, String> queryParams);

    UserDetailsResponse getUserDetails(Map<String, String> pathVariables);

    UserDetailsResponse getUserDetailsDummy(Map<String, String> pathVariables);
}
