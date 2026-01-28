package com.technonext.tripfinder.service.integration.impl;

import com.technonext.tripfinder.model.dto.request.TransactionRequest;
import com.technonext.tripfinder.model.dto.response.ApiResponse;
import com.technonext.tripfinder.model.dto.response.TransactionResponse;
import com.technonext.tripfinder.model.dto.response.UserPreferenceResponseDTO;
import com.technonext.tripfinder.security.util.SecurityUtils;
import com.technonext.tripfinder.service.integration.WalletService;
import com.technonext.tripfinder.utils.WebClientUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

import static com.technonext.tripfinder.constants.Constant.*;

@Service
@RequiredArgsConstructor
public class WalletServiceImpl implements WalletService {

    private final WebClientUtils webClientUtils;
    private final SecurityUtils securityUtils;

    @Override
    public TransactionResponse crateTransections(List<TransactionRequest> request, String secretKey, String token) {
        ParameterizedTypeReference<ApiResponse<TransactionResponse>> typeRef = new ParameterizedTypeReference<>() {
        };
        return webClientUtils.request(
                WALLET_SERVICE,
                CREATE_TRANSACTION,
                null,
                null,
                request,
                HttpMethod.GET,
                typeRef,
                token,
                secretKey
        ).getData();
    }

}
