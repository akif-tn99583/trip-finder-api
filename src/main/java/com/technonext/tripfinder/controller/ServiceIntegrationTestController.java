package com.technonext.tripfinder.controller;

import com.technonext.tripfinder.model.dto.request.BiddingDriverDTO;
import com.technonext.tripfinder.model.dto.request.BiddingRequestDTO;
import com.technonext.tripfinder.model.dto.request.EtaRequestDTO;
import com.technonext.tripfinder.model.dto.response.ApiResponse;
import com.technonext.tripfinder.model.dto.response.BiddingResponseDTO;
import com.technonext.tripfinder.model.dto.response.EtaResponseDTO;
import com.technonext.tripfinder.model.dto.response.MetaData;
import com.technonext.tripfinder.service.integration.BiddingService;
import com.technonext.tripfinder.service.integration.EtaService;
import com.technonext.tripfinder.utils.DateTimeUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.technonext.tripfinder.constants.ApiLinks.API_VERSION;

@Deprecated(since = "Only test purpose used")
@RestController
@RequestMapping(API_VERSION + "/test")
@RequiredArgsConstructor
public class ServiceIntegrationTestController {
    private final BiddingService biddingService;
    private final EtaService etaService;

    @PostMapping("/bidding/create-bidding-session")
    public ResponseEntity<ApiResponse<BiddingResponseDTO>> createBiddingSession(
            @RequestBody BiddingRequestDTO biddingRequestDTO) {
        BiddingResponseDTO created = biddingService.createBiddingSession(biddingRequestDTO);

        return ResponseEntity.ok(ApiResponse.<BiddingResponseDTO>builder()
                .status("success")
                .message("Suggested service created bidding session")
                .data(created)
                .meta(MetaData.builder()
                        .timestamp(DateTimeUtils.getIsoTimestamp())
                        .build())
                .build());
    }

    @PutMapping("/bidding/add-driver-to-bidding-session/{bidding-session-id}")
    public ResponseEntity<ApiResponse<BiddingResponseDTO>> addDriverToBiddingSession(
            @PathVariable(value = "bidding-session-id") String biddingSessionId,
            @RequestBody List<BiddingDriverDTO> drivers) {
        String message = biddingService.addDriverToBiddingSession(biddingSessionId, drivers);

        return ResponseEntity.ok(ApiResponse.<BiddingResponseDTO>builder()
                .status("success")
                .message(message)
                .meta(MetaData.builder()
                        .timestamp(DateTimeUtils.getIsoTimestamp())
                        .build())
                .build());
    }

    @PutMapping("/eta/trip-request-eta")
    public ResponseEntity<ApiResponse<EtaResponseDTO>> getTripRequestEta(
            @RequestBody EtaRequestDTO etaRequestDTO) {
        EtaResponseDTO etaResponseDTO = etaService.calculateRequestEta(etaRequestDTO);

        return ResponseEntity.ok(ApiResponse.<EtaResponseDTO>builder()
                .status("success")
                .data(etaResponseDTO)
                .meta(MetaData.builder()
                        .timestamp(DateTimeUtils.getIsoTimestamp())
                        .build())
                .build());
    }

}
