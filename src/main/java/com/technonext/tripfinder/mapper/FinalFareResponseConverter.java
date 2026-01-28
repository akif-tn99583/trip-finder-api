package com.technonext.tripfinder.mapper;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.technonext.tripfinder.enam.CancellationFeeStatus;
import com.technonext.tripfinder.model.dto.request.*;
import com.technonext.tripfinder.model.entity.TripCancellationFee;
import com.technonext.tripfinder.model.entity.TripTracker;
import com.technonext.tripfinder.repository.TripCancellationFeeRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class FinalFareResponseConverter {

    public static FinalFareRequestDTO toDTO(TripTracker tripTracker ,
                                            String userId,
                                            DriverStatusEndRequest dto,
                                            TripCancellationFeeRepository tripCancellationFeeRepository,
                                            ZoneInfoDTO zoneInfo,
                                            Integer finalDropOffEta,
                                            double finalDropOffDistance) {
        if (dto == null) {
            return null;
        }

        FinalFareRequestDTO finalFareRequestDTO = new FinalFareRequestDTO();
        if(tripTracker != null){
            finalFareRequestDTO.setService(ServiceCriteriaDTO.builder()
                            .serviceType(tripTracker.getService().getServiceType())
                            .serviceOption(tripTracker.getService().getServiceOption())
                            .serviceCategory(tripTracker.getService().getServiceCategory())
                            .scheduleType(tripTracker.getService().getScheduleType())
                            .tripType(tripTracker.getService().getTripType())
                            .bookingType(tripTracker.getService().getBookingType())
                    .build());

            finalFareRequestDTO.setPreviousCancelledTripServices(checkPendingCancellationFee(userId, tripCancellationFeeRepository));
            finalFareRequestDTO.setTripRequestId(tripTracker.getTripRequestId());
            finalFareRequestDTO.setTripSearchId(tripTracker.getTripSearchId());
            finalFareRequestDTO.setTripId(tripTracker.getTripId());
            finalFareRequestDTO.setUserId(userId);
            finalFareRequestDTO.setSurgeMultiplier(1.0); //TODO: need to implement with real data
            finalFareRequestDTO.setGotoPickUpAt(tripTracker.getGotoPickUpAt());
            finalFareRequestDTO.setArrivedAt(tripTracker.getArrivedAt());
            finalFareRequestDTO.setStartedAt(tripTracker.getStartedAt());
            finalFareRequestDTO.setEndedAt(tripTracker.getEndedAt());
            finalFareRequestDTO.setZoneInfo(zoneInfo);
            finalFareRequestDTO.setDriverId(tripTracker.getPairedDriverId());
            finalFareRequestDTO.setTripAcceptedTime(tripTracker.getPairedAt());
            finalFareRequestDTO.setFinalAgreedFare(tripTracker.getFare().getFinalAgreedFare());
            finalFareRequestDTO.setPaymentMethod(tripTracker.getPaymentMethod());

            if(tripTracker.getEta() != null){
                finalFareRequestDTO.setTimeUnit(tripTracker.getEta().getTimeUnit());
                finalFareRequestDTO.setDistanceUnit(tripTracker.getEta().getDistanceUnit());
                finalFareRequestDTO.setInitialPickUpEta(tripTracker.getEta().getPickUpEta());
                finalFareRequestDTO.setFinalPickUpEta(tripTracker.getEta().getFinalPickUpEta());
                finalFareRequestDTO.setInitialPickUpDistance(tripTracker.getEta().getPickUpDistance());
                finalFareRequestDTO.setFinalPickUpDistance(tripTracker.getEta().getFinalPickUpDistance());
                finalFareRequestDTO.setInitialDropOffEta(tripTracker.getEta().getDropOffEta());
                finalFareRequestDTO.setInitialDropOffDistance(tripTracker.getEta().getDropOffDistance());
            }

            if(tripTracker.getPromo() != null){
                finalFareRequestDTO.setAppliedPromoCampId(tripTracker.getPromo().getAppliedPromoCampId());
                finalFareRequestDTO.setAppliedPromoCode(tripTracker.getPromo().getAppliedPromoCode());
            }
        }

        finalFareRequestDTO.setFinalDropOffEta(finalDropOffEta);
        finalFareRequestDTO.setFinalDropOffDistance(finalDropOffDistance);

        return finalFareRequestDTO;
    }

    private static List<CancellationFeeServiceDetails> checkPendingCancellationFee
            (String userId, TripCancellationFeeRepository tripCancellationFeeRepository) {

        ObjectMapper objectMapper = new ObjectMapper();

        List<TripCancellationFee> pendingCancellationFeesByUser
                = tripCancellationFeeRepository.findAllByUserIdAndStatus(userId, CancellationFeeStatus.PENDING);

        if(pendingCancellationFeesByUser.isEmpty()){
            return new ArrayList<>();
        }

        return pendingCancellationFeesByUser.stream()
                .map(fee -> {
                    try {
                        return objectMapper.readValue(
                                fee.getServiceDetails(),
                                CancellationFeeServiceDetails.class
                        );
                    } catch (Exception e) {
                        throw new RuntimeException("Invalid serviceDetails JSON", e);
                    }
                })
                .collect(Collectors.toList());

    }

}
