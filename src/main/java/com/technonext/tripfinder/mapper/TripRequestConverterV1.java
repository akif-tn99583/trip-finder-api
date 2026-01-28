//package com.technonext.tripfinder.mapper;
//
//import com.technonext.tripfinder.model.dto.request.TripRequestDTO;
//import com.technonext.tripfinder.model.entity.TripRequest;
//
//import java.time.Instant;
//import java.util.UUID;
//
//public class TripRequestConverter {
//
//    public static TripRequest toEntity(TripRequestDTO dto){
//        return new TripRequest(UUID.randomUUID(),
//                 DateTimeUtils.createInstantNow(),
//                dto.getUserId(),
//                dto.getParticipantsId(),
//                dto.getTripDetails().getPassengerType().name(),
//                dto.getTripDetails().getTripType().name(),
//                dto.getTripDetails().getBookingType().name(),
//                dto.getTripDetails().getPickupTime(),
//                dto.getTripDetails().getScheduleType().name(),
//                dto.getTripDetails().getServiceOption().name(),
//                dto.getTripDetails().getServiceCategory().name(),
//                dto.getTripDetails().getScheduleType().name(),
//                "PROCESSING",
//                dto.getFare(),
//                dto.getDescription(),
//                null,
//                null,
//                0.0,
//                null,
//                null,
//                dto.getPickup().getLatitude(),
//                dto.getPickup().getLongitude(),
//                null,
//                null,
//                null,
//                dto.getDrop().getLatitude(),
//                dto.getDrop().getLongitude(),
//                0,
//                null
//        );
//    }
//}
