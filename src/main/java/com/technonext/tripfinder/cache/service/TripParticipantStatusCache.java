package com.technonext.tripfinder.cache.service;

import com.technonext.tripfinder.model.dto.TripEtaState;

import java.util.List;
import java.util.Set;

public interface TripParticipantStatusCache {

    void addPermanentBlockByTripRequestId(String tripRequestId, List<String> driverIds);
    void addTemporaryBlockByTripRequestId(String tripRequestId, String driverId);
    void addDeclinedListByTripRequestId(String tripRequestId, String participantId);
    void addTimeoutListByTripRequestId(String tripRequestId, String driverId);
    void addAcceptedDriverByTripRequestId(String tripRequestId, String driverId);
    void addPairedUserByTripRequestId(String tripRequestId, String userId);
    void addPairedUserByDriverId(String driverId, String userId);
    void addTripRequestIdByPairedUser(String tripRequestId, String userId);
    void addTripRequestIdByPairedDriver(String tripRequestId, String driverId);
    void addPairedDriverByTripRequestId(String tripRequestId, String driverId);

    void addTripStateByTripId(String tripId, TripEtaState tripEtaState);

    void addAutoAccept(String tripRequestId);
    void addDeclinedWithCount(String tripRequestId, String driverId);
    void addTokenByTripRequestId(String tripRequestId, String token);
    boolean isDriverPermanentBlock(String tripRequestId, String driverId);

    Set<String> getDriverPermanentBlockByTripRequestId(String tripRequestId);
    Set<String> getTemporaryBlockedByTripRequestId(String tripRequestId);
    Set<String> getDeclinedListByTripRequestId(String tripRequestId);
    Set<String> getTimeoutListByTripRequestId(String tripRequestId);
    Set<String> getAcceptedDriverByTripRequestId(String tripRequestId);
    String getPairedUserByTripRequestId(String tripRequestId);
    String getPairedUserByDriverId(String driverId);

    TripEtaState getTripStateByTripId(String tripId);

    String getTripRequestIdByPairedUser(String userId);
    Boolean isPairedDriver(String driverId);
    Boolean isPairedUser(String userId);
    Boolean isPairedUserWithTripRequestId(String tripRequestId, String userId);
    String getPairedDriverByTripRequestId(String tripRequestId);
    Boolean getAutoAccept(String tripRequestId);
    String getTokenByTripRequestId(String tripRequestId);

    void removeFromTemporaryBlockByDriver(String tripRequestId, String driverId);
    void removeFromPermanentBlockByDriver(String tripRequestId, String driverId);
    void removeFromTemporaryBlock(String tripRequestId);
    void removeFromPermanentBlock(String tripRequestId);
    void removeFromDeclinedList(String tripRequestId);
    void removeFromTimeoutList(String tripRequestId);
    void removeAcceptedForDriverList(String tripRequestId);
    void removePairedUserByTripRequestId(String tripRequestId);
    void removePairedUserByDriverId(String driverId);
    void removePairedDriverByTripRequestId(String tripRequestId);
    void removeTripRequestIdByPairedUser(String participantId);
    void removeTokenByTripRequestId(String tripRequestId);

    void setTripRequestCancelled(String tripRequestId);
    boolean isTripRequestCancelled(String tripRequestId);

    void clearAll(String tripRequestId);
    void removePairedUsers();

    // Forward Dispatch Lock methods
    void addDriverToForwardDispatch(String driverId, String tripRequestId);
    boolean isDriverInForwardDispatch(String driverId);
    void removeDriverFromForwardDispatch(String driverId);
    void updateForwardDispatchTTL(String driverId, String tripRequestId);
    String getForwardDispatchTripRequestId(String driverId);

    // Forward Dispatch Opt-Out methods
    void addDriverToForwardDispatchOptOut(String driverId, String tripId);
    boolean hasDriverOptedOutOfForwardDispatch(String driverId);
    void removeDriverFromForwardDispatchOptOut(String driverId);

    void clearForwardDispatchCache(String driverId);
}
