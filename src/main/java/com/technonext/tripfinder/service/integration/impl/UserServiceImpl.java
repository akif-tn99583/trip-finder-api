package com.technonext.tripfinder.service.integration.impl;

import com.technonext.tripfinder.model.dto.response.ApiResponse;
import com.technonext.tripfinder.model.dto.response.UserDetailsResponse;
import com.technonext.tripfinder.model.dto.response.UserPreferenceResponseDTO;
import com.technonext.tripfinder.security.util.SecurityUtils;
import com.technonext.tripfinder.service.integration.UserService;
import com.technonext.tripfinder.utils.WebClientUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;

import java.util.Map;

import static com.technonext.tripfinder.constants.Constant.*;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final WebClientUtils webClientUtils;
    private final SecurityUtils securityUtils;

    @Override
    public UserPreferenceResponseDTO getServicePreferences(Map<String, String> pathVariables, Map<String, String> queryParams) {
        ParameterizedTypeReference<ApiResponse<UserPreferenceResponseDTO>> typeRef = new ParameterizedTypeReference<>() {
        };
        return webClientUtils.request(
                USER_SERVICE,
                ENDPOINT_SERVICE_PREFERENCES,
                pathVariables,
                queryParams,
                null,
                HttpMethod.GET,
                typeRef,
                securityUtils.getCurrentAccessTokenWithBearerPrefix(),
                null
        ).getData();
    }

    @Override
    public UserDetailsResponse getUserDetails(Map<String, String> pathVariables) {
        ParameterizedTypeReference<ApiResponse<UserDetailsResponse>> typeRef = new ParameterizedTypeReference<>() {
        };
        return webClientUtils.request(
                USER_SERVICE,
                ENDPOINT_USER_DETAILS,
                pathVariables,
                null,
                null,
                HttpMethod.GET,
                typeRef,
                null,
                null
        ).getData();
    }

    @Override
    public UserDetailsResponse getUserDetailsDummy(Map<String, String> pathVariables) {
        return UserDetailsResponse.builder().userId(pathVariables.get("userId"))
                .fullName("Dummy User")
                .mobileNumber("+8800000000000")
                .email("somthing@gamil.com")
                .build();
    }

    public static UserDetailsResponse dummy() {
        UserDetailsResponse user = new UserDetailsResponse();
        user.setUserId("12345");
        user.setFullName("John Doe");
        user.setMobileNumber("+8801712345678");
        user.setEmail("john.doe@example.com");
        user.setProfilePicturePath("https://example.com/images/john-doe.jpg");
        user.setRating(4.8);
        user.setAccountStatus("ACTIVE");
        return user;
    }

}
