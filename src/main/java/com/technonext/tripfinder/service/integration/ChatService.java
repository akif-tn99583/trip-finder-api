package com.technonext.tripfinder.service.integration;

import com.technonext.tripfinder.model.dto.request.ChatSessionCloseRequest;
import com.technonext.tripfinder.model.dto.request.ChatSessionRequest;
import com.technonext.tripfinder.model.dto.response.ChatSessionResponse;

public interface ChatService {
    ChatSessionResponse chatSessionOpen(ChatSessionRequest chatSessionRequest, String token);
    String chatSessionClose(ChatSessionCloseRequest chatSessionCloseRequest, String token);

}
