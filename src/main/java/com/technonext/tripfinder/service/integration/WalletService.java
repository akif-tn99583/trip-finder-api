package com.technonext.tripfinder.service.integration;

import com.technonext.tripfinder.model.dto.request.TransactionRequest;
import com.technonext.tripfinder.model.dto.response.TransactionResponse;

import java.util.List;

public interface WalletService {
    TransactionResponse crateTransections(List<TransactionRequest> request, String secretKey, String token);
}
