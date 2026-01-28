package com.technonext.tripfinder.cache.service.impl;

import com.technonext.tripfinder.cache.service.BiddingResponseCache;
import com.technonext.tripfinder.cache.service.Cacheable;
import com.technonext.tripfinder.model.dto.response.BiddingResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BiddingResponseCacheImpl implements BiddingResponseCache {

    @Value("${tripfinder.redis.prefix}")
    private String prefix;
    private final Cacheable cacheable;
    private static final long TTL_SECONDS = 600;

    private String biddingKey(String tripRequestId) {
        return prefix + ":" + tripRequestId + ":biddingResponse";
    }

    @Override
    public void saveBiddingResponse(String tripRequestId, BiddingResponseDTO response) {
        cacheable.save(biddingKey(tripRequestId), response, TTL_SECONDS);
    }

    @Override
    public BiddingResponseDTO getBiddingStatus(String tripRequestId) {
        return cacheable.get(biddingKey(tripRequestId), BiddingResponseDTO.class);
    }

}
