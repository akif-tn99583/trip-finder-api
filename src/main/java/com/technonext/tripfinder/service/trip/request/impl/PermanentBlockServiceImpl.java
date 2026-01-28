package com.technonext.tripfinder.service.trip.request.impl;

import com.technonext.tripfinder.cache.service.TripParticipantStatusCache;
import com.technonext.tripfinder.enam.EventType;
import com.technonext.tripfinder.enam.TripStatus;
import com.technonext.tripfinder.model.dto.response.DriverInfoResponseDTO;
import com.technonext.tripfinder.model.dto.response.ParticipantResponseDTO;
import com.technonext.tripfinder.model.dto.response.PreFilterResult;
import com.technonext.tripfinder.model.entity.TripTracker;
import com.technonext.tripfinder.repository.TripTrackerRepository;
import com.technonext.tripfinder.service.trip.request.PermanentBlockService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Primary
@RequiredArgsConstructor
@Slf4j
public class PermanentBlockServiceImpl implements PermanentBlockService {

    private final TripParticipantStatusCache tripParticipantStatusCache;
    private final TripTrackerRepository tripTrackerRepository;
    private final static Integer MAX_ACTIVE_TRIP_COUNT = 2;

    @Override
    public void addPermanentBlocks(String tripRequestId, List<String> driverIds) {

        if (driverIds == null || driverIds.isEmpty()) {
            return;
        }
        tripParticipantStatusCache.addPermanentBlockByTripRequestId(tripRequestId, driverIds);
        log.info("Added {} permanent blocks for tripRequestId={}", driverIds.size(), tripRequestId);

    }

    @Override
    public Set<String> getPermanentBlockedDrivers(String tripRequestId) {
        Set<String> blocked = tripParticipantStatusCache.getDriverPermanentBlockByTripRequestId(tripRequestId);
        return blocked != null ? blocked : Set.of();
    }

    @Override
    public List<ParticipantResponseDTO> filterBlockedDrivers(
            String tripRequestId,
            List<ParticipantResponseDTO> drivers
    ) {
        if (drivers == null || drivers.isEmpty()) {
            return drivers;
        }

        Set<String> blocked = getPermanentBlockedDrivers(tripRequestId);

        if (blocked.isEmpty()) {
            return drivers;
        }

        int before = drivers.size();

        List<ParticipantResponseDTO> filtered = drivers.stream()
                .filter(d -> !blocked.contains(d.getParticipantId()))
                .toList();

        log.info("Filtered {} blocked drivers for tripRequestId={}",
                before - filtered.size(), tripRequestId);

        return filtered;
    }


    @Override
    public PreFilterResult preFilterForwardDispatchDrivers(List<ParticipantResponseDTO> currentBatch,
                                                            List<DriverInfoResponseDTO> driverInfo) {

        Map<String, DriverInfoResponseDTO> driverInfoMap =
                driverInfo.stream()
                        .collect(Collectors.toMap(
                                DriverInfoResponseDTO::getDriverId,
                                Function.identity()
                        ));

        List<ParticipantResponseDTO> filteredParticipants =
                currentBatch.stream()
                        .filter(participant -> {

                            DriverInfoResponseDTO driver =
                                    driverInfoMap.get(participant.getParticipantId());

                            if (driver == null) {
                                return false;
                            }

                            // Filter out drivers without assigned vehicle
                            if (driver.getAssignedVehicle() == null) {
                                log.debug("Filtering out driver {} - no assigned vehicle",
                                        driver.getDriverId());
                                return false;
                            }

                            if (participant.getEventType() == EventType.ONLINE) {
                                return true;
                            }

                            if (tripParticipantStatusCache.hasDriverOptedOutOfForwardDispatch(driver.getDriverId())) {
                                log.debug("Filtering out driver {} - opted out of forward dispatch",
                                        driver.getDriverId());
                                return false;
                            }

                            // Filter out drivers already in forward dispatch
                            if (tripParticipantStatusCache.isDriverInForwardDispatch(driver.getDriverId())) {
                                log.info("Filtering out driver {} - already has pending forward dispatch request",
                                        driver.getDriverId());
                                return false;
                            }

                            if (exceedsMaxTripCount(driver)) {
                                log.info("Filtering out driver {} - already on a trip", driver.getDriverId());
                                return false;
                            }

                            if(hasEligibleTripStatus(driver)) {
                                log.info("Filtering out driver {} - already on a trip (old check)", driver.getDriverId());
                                return false;
                            }
                            return hasForwardDispatchPreference(driver);
                        })
                        .toList();

        Set<String> allowedDriverIds =
                filteredParticipants.stream()
                        .map(ParticipantResponseDTO::getParticipantId)
                        .collect(Collectors.toSet());

        List<DriverInfoResponseDTO> filteredDriverInfo =
                driverInfo.stream()
                        .filter(d -> allowedDriverIds.contains(d.getDriverId()))
                        .toList();

        return new PreFilterResult(filteredParticipants, filteredDriverInfo);

    }

    @Override
    public void lockDriversForForwardDispatch(List<ParticipantResponseDTO> drivers,
                                               String tripRequestId) {

        for (ParticipantResponseDTO driver : drivers) {
            try {
                // Only lock drivers that are on a trip event
                if (driver.getEventType() == EventType.TRIP) {
                    tripParticipantStatusCache.addDriverToForwardDispatch(
                            driver.getParticipantId(),
                            tripRequestId
                    );
                    log.info("Locked driver {} for forward dispatch on trip {}",
                            driver.getParticipantId(), tripRequestId);
                }
            } catch (Exception e) {
                log.error("Error locking driver {} for forward dispatch: {}",
                        driver.getParticipantId(), e.getMessage(), e);
            }
        }

    }

    @Override
    public boolean exceedsMaxTripCount(DriverInfoResponseDTO driver) {
        List<TripTracker> tripTracker = tripTrackerRepository.findRunningTripByDriverId(driver.getDriverId());

        return tripTracker.size() >= MAX_ACTIVE_TRIP_COUNT;
    }

    @Override
    public boolean hasEligibleTripStatus(DriverInfoResponseDTO driver) {
        List<TripTracker> tripTracker = tripTrackerRepository.findRunningTripByDriverId(driver.getDriverId());

        return tripTracker.stream()
                .anyMatch(trip ->
                        trip.getStatus() == TripStatus.GO_TO_PICKUP ||
                                trip.getStatus() == TripStatus.ARRIVED
                );
    }

    @Override
    public boolean hasForwardDispatchPreference(DriverInfoResponseDTO driver) {

        if (driver.getPreferences() == null
                || driver.getPreferences().getServices() == null) {
            return false;
        }

        return driver.getPreferences().getServices().stream()
                .filter(service -> service.getPreferences() != null
                        && Objects.equals(service.getCategory(), "Rides"))
                .flatMap(service -> service.getPreferences().stream())
                .anyMatch(pref ->
                        "Forward Dispatch".equalsIgnoreCase(pref.getName()));
    }

}
