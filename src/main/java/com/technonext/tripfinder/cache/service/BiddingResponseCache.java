package com.technonext.tripfinder.cache.service;

import com.technonext.tripfinder.model.dto.response.BiddingResponseDTO;

public interface BiddingResponseCache {
  void saveBiddingResponse(String tripRequestId, BiddingResponseDTO response);
  BiddingResponseDTO getBiddingStatus(String tripRequestId);
}
