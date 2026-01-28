package com.technonext.tripfinder.cache.service;

import java.util.UUID;

public interface TripSearchCacheService {
    void saveRequest(UUID tripSearchId, Object value);
    void saveResponse(UUID tripSearchId, Object value);
    <T> T getRequest(UUID tripSearchId, Class<T> clazz);
    <T> T getResponse(UUID tripSearchId, Class<T> clazz);
    void deleteRequest(UUID tripSearchId);
    void deleteResponse(UUID tripSearchId);
}


