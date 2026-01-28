package com.technonext.tripfinder.cache.service.impl;

import com.technonext.tripfinder.cache.service.Cacheable;
import com.technonext.tripfinder.cache.service.TripSearchCacheService;
import com.technonext.tripfinder.enam.RedisKeyPrefix;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TripSearchCacheServiceImpl implements TripSearchCacheService {

    private final Cacheable cacheable;
    private static final long TTL = 600;

    @Override
    public void saveRequest(UUID tripSearchId, Object value) {
        String key = RedisKeyPrefix.TRIP_SEARCH_REQUEST.prefix() + ":" + tripSearchId;
        cacheable.save(key, value, TTL);
    }

    @Override
    public void saveResponse(UUID tripSearchId, Object value) {
        String key = RedisKeyPrefix.TRIP_SEARCH_RESPONSE.prefix() + ":" + tripSearchId;
        cacheable.save(key, value, TTL);
    }

    @Override
    public <T> T getRequest(UUID tripSearchId, Class<T> clazz) {
        String key = RedisKeyPrefix.TRIP_SEARCH_REQUEST.prefix() + ":" + tripSearchId;
        return cacheable.get(key, clazz);
    }

    @Override
    public <T> T getResponse(UUID tripSearchId, Class<T> clazz) {
        String key = RedisKeyPrefix.TRIP_SEARCH_RESPONSE.prefix() + ":" + tripSearchId;
        return cacheable.get(key, clazz);
    }

    @Override
    public void deleteRequest(UUID tripSearchId) {
        String key = RedisKeyPrefix.TRIP_SEARCH_REQUEST.prefix() + ":" + tripSearchId;
        cacheable.delete(key);
    }

    @Override
    public void deleteResponse(UUID tripSearchId) {
        String key = RedisKeyPrefix.TRIP_SEARCH_RESPONSE.prefix() + ":" + tripSearchId;
        cacheable.delete(key);
    }
}

