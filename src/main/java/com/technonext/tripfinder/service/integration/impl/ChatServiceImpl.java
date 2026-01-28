package com.technonext.tripfinder.service.integration.impl;

import com.technonext.tripfinder.model.dto.request.ChatSessionCloseRequest;
import com.technonext.tripfinder.model.dto.request.ChatSessionRequest;
import com.technonext.tripfinder.model.dto.response.ApiResponse;
import com.technonext.tripfinder.model.dto.response.ChatSessionResponse;
import com.technonext.tripfinder.service.integration.ChatService;
import com.technonext.tripfinder.utils.WebClientUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;

import static com.technonext.tripfinder.constants.Constant.*;

@Service
@RequiredArgsConstructor
public class ChatServiceImpl implements ChatService {

    private final WebClientUtils webClientUtils;

    @Override
    public ChatSessionResponse chatSessionOpen(ChatSessionRequest chatSessionRequest, String token) {

        ParameterizedTypeReference<ApiResponse<ChatSessionResponse>> typeRef = new ParameterizedTypeReference<>() {};

        return webClientUtils.request(
                CHAT_SERVICE,
                CHAT_SESSION_OPEN,
                null,
                null,
                chatSessionRequest,
                HttpMethod.POST,
                typeRef,
                token,
                null
        ).getData();
    }

    @Override
    public String chatSessionClose(ChatSessionCloseRequest chatSessionCloseRequest, String token) {

        ParameterizedTypeReference<ApiResponse<String>> typeRef = new ParameterizedTypeReference<>() {};

        return webClientUtils.request(
                CHAT_SERVICE,
                CHAT_SESSION_CLOSE,
                null,
                null,
                chatSessionCloseRequest,
                HttpMethod.PUT,
                typeRef,
                token,
                null
        ).getData();
    }
}
