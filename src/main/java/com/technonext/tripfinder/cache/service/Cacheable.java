package com.technonext.tripfinder.cache.service;


public interface Cacheable {
    void save(String key, Object value, long ttlSeconds);
    void saveWithoutTTL(String key, Object value);
    <T> T get(String key, Class<T> clazz);
    void delete(String key);
    void deleteKeysByPattern(String pattern);
}


