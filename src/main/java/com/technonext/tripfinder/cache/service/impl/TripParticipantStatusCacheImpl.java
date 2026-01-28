package com.technonext.tripfinder.cache.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.technonext.tripfinder.cache.service.Cacheable;
import com.technonext.tripfinder.cache.service.TripParticipantStatusCache;
import com.technonext.tripfinder.model.dto.TripEtaState;
import com.technonext.tripfinder.model.dto.request.StatusDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@SuppressWarnings("unchecked")
public class TripParticipantStatusCacheImpl implements TripParticipantStatusCache {

    @Value("${tripfinder.participant.decline.feature-enabled}")
    private Boolean declineFeatureEnabled;

    @Value("${tripfinder.participant.decline.threshold}")
    private Integer declineThreshold;

    @Value("${tripfinder.redis.prefix}")
    private String prefix;

    private final Cacheable cacheable;
    private static final long TTL_SECONDS = 600;
    private static final long FORWARD_DISPATCH_TTL_SECONDS = 60;


    private String driverPermanentBlockByTripRequestIdKey(String tripRequestId) {
        return prefix + ":tripRequestId:" + tripRequestId + ":participants:permanentBlock";
    }

    private String temporaryBlockByTripRequestIdKey(String tripRequestId) {
        return prefix + ":tripRequestId:" + tripRequestId + ":participants:temporaryBlock";
    }

    private String declinedListByTripRequestIdKey(String tripRequestId) {
        return prefix + ":tripRequestId:" + tripRequestId + ":participants:declined";
    }

    private String timeoutListByTripRequestIdKey(String tripRequestId) {
        return prefix + ":tripRequestId:" + tripRequestId + ":participants:timeout";
    }

    private String declinedWithCount(String tripRequestId) {
        return prefix + ":tripRequestId:" + tripRequestId + ":participants:declinedWithCount";
    }

    private String acceptedDriverByTripRequestIdKey(String tripRequestId) {
        return prefix + ":tripRequestId:" + tripRequestId + ":participants:accepted";
    }

    private String pairedUserByTripRequestIdKey(String tripRequestId) {
        return prefix + ":tripRequestId:" + tripRequestId + ":paired:user";
    }

    private String pairedUserByDriverIdKey(String driverId) {
        return "trip:driverId:" + driverId + ":paired:user";
    }

    private String tripRequestIdByPairedUserKey(String userId) {
        return prefix + ":user:" + userId + ":paired:tripRequestId";
    }

    private String tripRequestIdByPairedDriverKey(String driverId) {
        return prefix + ":driverId:" + driverId + ":paired:tripRequestId";
    }

    private String pairedDriverByTripRequestIdKey(String tripRequestId) {
        return prefix + ":tripRequestId:" + tripRequestId + ":paired:driver";
    }

    private String autoAcceptedKey(String tripRequestId) {
        return prefix + ":tripRequestId:" + tripRequestId + ":autoAccepted";
    }

    public String getTripCancelledKey(String tripRequestId) {
        return prefix + ":tripRequestId:" + tripRequestId + ":cancelled";
    }

    public String getTripRequestTokenKey(String tripRequestId) {
        return prefix + ":tripRequestId:" + tripRequestId + ":token";
    }

    public String getTripStateKeyForEta(String tripId) {
        return prefix + ":state:" + tripId + ":eta";
    }

    private String forwardDispatchByDriverIdKey(String driverId) {
        return prefix + ":forwardDispatch"  + ":driverId:" + driverId;
    }

    private String forwardDispatchRequestStopByDriverIdKey(String driverId) {
        return prefix + ":forwardDispatchRequestStop"  + ":driverId:" + driverId;
    }



    @Override
    public void addPermanentBlockByTripRequestId(String tripRequestId, List<String> driverIds) {

        String key = driverPermanentBlockByTripRequestIdKey(tripRequestId);

        Set<String> existing = cacheable.get(key, Set.class);
        if (existing == null) {
            existing = new HashSet<>();
        }

        existing.addAll(driverIds);

        cacheable.save(key, existing, TTL_SECONDS);

    }

    @Override
    public boolean isDriverPermanentBlock(String tripRequestId, String driverId) {
        List<String> rejectedDrivers = cacheable.get(driverPermanentBlockByTripRequestIdKey(tripRequestId), List.class);
        if (rejectedDrivers != null) {
            return rejectedDrivers.contains(driverId);
        }
        return false;
    }

    @Override
    public Set<String> getDriverPermanentBlockByTripRequestId(String tripRequestId){
        return cacheable.get(driverPermanentBlockByTripRequestIdKey(tripRequestId), Set.class);
    }

    @Override
    public void addTemporaryBlockByTripRequestId(String tripRequestId, String  driverId) {
        String key = temporaryBlockByTripRequestIdKey(tripRequestId);

        Set<String> existing = cacheable.get(key, Set.class);
        if (existing == null) {
            existing = new HashSet<>();
        }

        existing.add(driverId);

        cacheable.save(key, existing, TTL_SECONDS);
    }

    @Override
    public void addDeclinedListByTripRequestId(String tripRequestId, String participantId) {

        String key = declinedListByTripRequestIdKey(tripRequestId);

        Set<String> existing = cacheable.get(key, Set.class);
        if (existing == null) {
            existing = new HashSet<>();
        }

        existing.add(participantId);

        cacheable.save(key, existing, TTL_SECONDS);
    }

    @Override
    public void addDeclinedWithCount(String tripRequestId, String driverId) {
        String key = declinedWithCount(tripRequestId);

        List<?> rawList = cacheable.get(key, List.class);
        List<StatusDTO> statusList = new ArrayList<>();

        if (rawList != null) {
            ObjectMapper mapper = new ObjectMapper();
            for (Object obj : rawList) {
                statusList.add(mapper.convertValue(obj, StatusDTO.class));
            }
        }

        boolean updated = false;
        for (StatusDTO status : statusList) {
            if (status.getId().equals(driverId)) {
                status.setCount(status.getCount() + 1);
                updated = true;
                break;
            }
        }

        if (!updated) {
            statusList.add(new StatusDTO(driverId, 1));
        }

        cacheable.save(key, statusList, TTL_SECONDS);
    }

    @Override
    public void addTokenByTripRequestId(String tripRequestId, String token) {
        cacheable.save(getTripRequestTokenKey(tripRequestId), token, TTL_SECONDS);
    }


    @Override
    public void addTimeoutListByTripRequestId(String tripRequestId, String driverId) {

        String key = timeoutListByTripRequestIdKey(tripRequestId);

        Set<String> existing = cacheable.get(key, Set.class);
        if (existing == null) {
            existing = new HashSet<>();
        }

        existing.add(driverId);

        cacheable.save(key, existing, TTL_SECONDS);

    }

    @Override
    public void addAcceptedDriverByTripRequestId(String tripRequestId, String driverId) {

        String key = acceptedDriverByTripRequestIdKey(tripRequestId);

        Set<String> existing = cacheable.get(key, Set.class);
        if (existing == null) {
            existing = new HashSet<>();
        }

        existing.add(driverId);

        cacheable.save(key, existing, TTL_SECONDS);
    }

    @Override
    public void addPairedUserByTripRequestId(String tripRequestId, String userId) {
        cacheable.save(pairedUserByTripRequestIdKey(tripRequestId), userId, TTL_SECONDS);
    }

    @Override
    public void addPairedUserByDriverId(String driverId, String userId) {
        cacheable.save(pairedUserByDriverIdKey(driverId), userId, TTL_SECONDS);
    }

    @Override
    public void addTripRequestIdByPairedUser(String tripRequestId, String userId) {
        cacheable.save(tripRequestIdByPairedUserKey(userId), tripRequestId, TTL_SECONDS);
    }

    @Override
    public void addTripRequestIdByPairedDriver(String tripRequestId, String driverId) {
        cacheable.save(tripRequestIdByPairedDriverKey(driverId), tripRequestId, TTL_SECONDS);
    }

    @Override
    public void addPairedDriverByTripRequestId(String tripRequestId, String driverId) {
        cacheable.save(pairedDriverByTripRequestIdKey(tripRequestId), driverId, TTL_SECONDS);
    }

    @Override
    public void addTripStateByTripId(String tripId, TripEtaState tripEtaState) {
        cacheable.save(getTripStateKeyForEta(tripId), tripEtaState, TTL_SECONDS);
    }

    @Override
    public void addAutoAccept(String tripRequestId) {
        cacheable.save(autoAcceptedKey(tripRequestId), true, TTL_SECONDS);
    }

    @Override
    public String getPairedUserByTripRequestId(String tripRequestId) {
        return cacheable.get(pairedUserByTripRequestIdKey(tripRequestId), String.class);
    }

    @Override
    public String getPairedUserByDriverId(String driverId) {
        return cacheable.get(pairedUserByDriverIdKey(driverId), String.class);
    }

    @Override
    public TripEtaState getTripStateByTripId(String tripId) {
        return cacheable.get(getTripStateKeyForEta(tripId), TripEtaState.class);
    }

    @Override
    public String getTripRequestIdByPairedUser(String userId) {
        return cacheable.get(tripRequestIdByPairedUserKey(userId), String.class);
    }

    @Override
    public Boolean isPairedDriver(String driverId) {
        String tripRequestId = cacheable.get(tripRequestIdByPairedDriverKey(driverId), String.class);
        return tripRequestId != null;
    }

    @Override
    public Boolean isPairedUser(String userId) {
        return getTripRequestIdByPairedUser(userId) != null;
    }

    @Override
    public Boolean isPairedUserWithTripRequestId(String tripRequestId, String participantId) {
        String acceptedUserId = cacheable.get(pairedUserByTripRequestIdKey(tripRequestId), String.class);
        if (acceptedUserId != null) {
            return acceptedUserId.equals(participantId);
        }
        return false;
    }

    @Override
    public String getPairedDriverByTripRequestId(String tripRequestId) {
        return cacheable.get(pairedDriverByTripRequestIdKey(tripRequestId), String.class);
    }

    @Override
    public Boolean getAutoAccept(String tripRequestId) {
        Boolean autoAccept = cacheable.get(autoAcceptedKey(tripRequestId), Boolean.class);
        if(autoAccept == null){
            return false;
        }
        return autoAccept;
    }

    @Override
    public String getTokenByTripRequestId(String tripRequestId) {
        return cacheable.get(getTripRequestTokenKey(tripRequestId), String.class);
    }

    @Override
    public void removeFromTemporaryBlockByDriver(String tripRequestId, String driverId) {
        removeFromSet(temporaryBlockByTripRequestIdKey(tripRequestId), driverId);
    }

    @Override
    public void removeFromPermanentBlockByDriver(String tripRequestId, String driverId) {
        removeFromSet(driverPermanentBlockByTripRequestIdKey(tripRequestId), driverId);
    }

    @Override
    public void removeFromTemporaryBlock(String tripRequestId) {
        cacheable.delete(temporaryBlockByTripRequestIdKey(tripRequestId));
    }

    @Override
    public void removeFromPermanentBlock(String tripRequestId) {
        cacheable.delete(driverPermanentBlockByTripRequestIdKey(tripRequestId));
    }

    @Override
    public Set<String> getTemporaryBlockedByTripRequestId(String tripRequestId) {
        return cacheable.get(temporaryBlockByTripRequestIdKey(tripRequestId), Set.class);
    }

    @Override
    public Set<String> getDeclinedListByTripRequestId(String tripRequestId) {
        return cacheable.get(declinedListByTripRequestIdKey(tripRequestId), Set.class);
    }

    @Override
    public Set<String> getTimeoutListByTripRequestId(String tripRequestId) {
        return cacheable.get(timeoutListByTripRequestIdKey(tripRequestId), Set.class);
    }

    @Override
    public Set<String> getAcceptedDriverByTripRequestId(String tripRequestId) {
        return getSet(acceptedDriverByTripRequestIdKey(tripRequestId));
    }

    @Override
    public void removeFromDeclinedList(String tripRequestId) {
        cacheable.delete(declinedListByTripRequestIdKey(tripRequestId));
    }

    @Override
    public void removeFromTimeoutList(String tripRequestId) {
        cacheable.delete(timeoutListByTripRequestIdKey(tripRequestId));
    }

    @Override
    public void removeAcceptedForDriverList(String tripRequestId) {
        cacheable.delete(acceptedDriverByTripRequestIdKey(tripRequestId));
    }

    @Override
    public void removePairedUserByTripRequestId(String tripRequestId) {
        cacheable.delete(pairedUserByTripRequestIdKey(tripRequestId));
    }

    @Override
    public void removePairedUserByDriverId(String driverId) {
        String userId = cacheable.get(pairedUserByDriverIdKey(driverId), String.class);
        if (userId != null) {
            cacheable.delete(tripRequestIdByPairedUserKey(userId));
        }
        cacheable.delete(pairedUserByDriverIdKey(driverId));
    }

    @Override
    public void removePairedDriverByTripRequestId(String tripRequestId) {
        String driverId = cacheable.get(pairedDriverByTripRequestIdKey(tripRequestId), String.class);
        if (driverId != null) {
            cacheable.delete(tripRequestIdByPairedDriverKey(driverId));
        }
        cacheable.delete(pairedDriverByTripRequestIdKey(tripRequestId));
    }

    @Override
    public void removeTripRequestIdByPairedUser(String participantId) {
        cacheable.delete(tripRequestIdByPairedUserKey(participantId));
    }

    @Override
    public void removeTokenByTripRequestId(String tripRequestId) {
        cacheable.delete(getTripRequestTokenKey(tripRequestId));
    }

    //forward dispatch related methods
    @Override
    public void addDriverToForwardDispatch(String driverId, String tripRequestId) {
        String key = forwardDispatchByDriverIdKey(driverId);
        cacheable.save(key, tripRequestId, FORWARD_DISPATCH_TTL_SECONDS);
    }

    @Override
    public boolean isDriverInForwardDispatch(String driverId) {
        String key = forwardDispatchByDriverIdKey(driverId);
        String tripRequestId = cacheable.get(key, String.class);
        return tripRequestId != null;
    }

    @Override
    public void removeDriverFromForwardDispatch(String driverId) {
        if(isDriverInForwardDispatch(driverId)) {
            cacheable.delete(forwardDispatchByDriverIdKey(driverId));
        }
    }

    @Override
    public void updateForwardDispatchTTL(String driverId, String tripRequestId) {
        String key = forwardDispatchByDriverIdKey(driverId);
        // Update TTL by re-saving with same value
        cacheable.save(key, tripRequestId, FORWARD_DISPATCH_TTL_SECONDS);
    }

    @Override
    public String getForwardDispatchTripRequestId(String driverId) {
        String key = forwardDispatchByDriverIdKey(driverId);
        return cacheable.get(key, String.class);
    }

    //forward dispatch opt-out methods

    //Add driver to forward dispatch opt-out for a specific trip
    @Override
    public void addDriverToForwardDispatchOptOut(String driverId, String tripId) {
        String key = forwardDispatchRequestStopByDriverIdKey(driverId);
        cacheable.saveWithoutTTL(key, tripId);
    }

    //Check if driver has opted out for a specific trip
    @Override
    public boolean hasDriverOptedOutOfForwardDispatch(String driverId) {
        String optedOutTrip = cacheable.get(forwardDispatchRequestStopByDriverIdKey(driverId), String.class);

        return optedOutTrip != null;
    }

    // Remove driver from opt-out for a specific trip
    @Override
    public void removeDriverFromForwardDispatchOptOut(String driverId) {
        if(hasDriverOptedOutOfForwardDispatch(driverId)) {
            cacheable.delete(forwardDispatchRequestStopByDriverIdKey(driverId));
        }
    }

    @Override
    public void removePairedUsers() {
        cacheable.deleteKeysByPattern("trip:user:*:paired:tripRequestId");
    }

    @Override
    public void clearAll(String tripRequestId) {
        removeFromTemporaryBlock(tripRequestId);
        removeFromPermanentBlock(tripRequestId);
        removeFromDeclinedList(tripRequestId);
        removeFromTimeoutList(tripRequestId);
        removeAcceptedForDriverList(tripRequestId);
        removePairedUserByTripRequestId(tripRequestId);
        removePairedDriverByTripRequestId(tripRequestId);
        removeTokenByTripRequestId(tripRequestId);
    }

    @Override
    public void setTripRequestCancelled(String tripRequestId) {
        String key = getTripCancelledKey(tripRequestId);
        cacheable.save(key, true, TTL_SECONDS);
    }

    @Override
    public boolean isTripRequestCancelled(String tripRequestId) {
        String key = getTripCancelledKey(tripRequestId);
        Boolean cancelled = cacheable.get(key, Boolean.class);
        return cancelled != null && cancelled;
    }

    private void addToSet(String key, String participantId) {
        Set<String> set = getSet(key);
        set.add(participantId);
        cacheable.save(key, set, TTL_SECONDS);
    }

    private void removeFromSet(String key, String participantId) {
        Set<String> set = getSet(key);
        set.remove(participantId);
        cacheable.save(key, set, TTL_SECONDS);
    }

    private Set<String> getSet(String key) {
        Set<String> set = cacheable.get(key, Set.class);
        return set != null ? new HashSet<>(set) : new HashSet<>();
    }

    @Override
    public void clearForwardDispatchCache(String driverId)
    {
        removeDriverFromForwardDispatch(driverId);
        removeDriverFromForwardDispatchOptOut(driverId);
    }
}