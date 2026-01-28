package com.technonext.tripfinder.service.trip;

import com.technonext.tripfinder.enam.TripRequestStatus;
import com.technonext.tripfinder.enam.TripState;
import com.technonext.tripfinder.enam.TripStatus;
import com.technonext.tripfinder.exception.NotFoundException;
import com.technonext.tripfinder.exception.TripProcessingException;
import com.technonext.tripfinder.mapper.TripRequestDtoConverter;
import com.technonext.tripfinder.model.dto.TripRequestResponseDTO;
import com.technonext.tripfinder.model.dto.request.TripRequestDTO;
import com.technonext.tripfinder.model.dto.request.TripTrackerDTO;
import com.technonext.tripfinder.model.dto.request.UserTripStatusRequestDTO;
import com.technonext.tripfinder.model.dto.response.ActiveBidsResponse;
import com.technonext.tripfinder.model.dto.response.TripCurrentStatusResponseDTO;
import com.technonext.tripfinder.model.dto.response.UserBiddingSessionDetailsResponse;
import com.technonext.tripfinder.model.entity.TripRequest;
import com.technonext.tripfinder.repository.TripRequestRepository;
import com.technonext.tripfinder.service.integration.BiddingService;
import com.technonext.tripfinder.service.trip.request.impl.TripRequestCurrentStatusServiceImpl;
import com.technonext.tripfinder.service.trip.track.impl.TripTrackerCurrentStatusServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

import static com.technonext.tripfinder.constants.status_dictionary.TripTrackerStatusDictionary.NO_TRIP_FOUND_ERROR;

@Service
@RequiredArgsConstructor
@Slf4j
public class TripCurrentStatusImpl implements TripCurrentStatus {

    private final BiddingService biddingService;
    private final TripRequestRepository tripRequestRepository;
    private final TripTrackerCurrentStatusServiceImpl tripTrackerCurrentStatusServiceImpl;
    private final TripRequestCurrentStatusServiceImpl tripRequestCurrentStatusServiceImpl;

    private final String CLASS_NAME = this.getClass().getSimpleName();

    @Override
    public TripCurrentStatusResponseDTO getTripCurrentStatus(UserTripStatusRequestDTO request, String token) {

        if ("USER".equalsIgnoreCase(request.getUserType())) {
            return getUserTripStatus(request, token);
        }

        if ("DRIVER".equalsIgnoreCase(request.getUserType())) {
            return getDriverTripStatus(request, token);
        }

        // 🔴 NOTHING FOUND → THROW EXCEPTION
        log.error(
                "{}::getTripCurrentStatus - Trip not found for userId={}, userType={}",
                CLASS_NAME,
                request.getUserId(),
                request.getUserType()
        );

        throw new NotFoundException(
                NO_TRIP_FOUND_ERROR.getStatusCode(),
                NO_TRIP_FOUND_ERROR.getMessage()
        );
    }

    private TripCurrentStatusResponseDTO getUserTripStatus(UserTripStatusRequestDTO request, String token) {
        // Check Trip Request State
        TripRequestResponseDTO tripRequestResponseDTO =
                tripRequestCurrentStatusServiceImpl.tripRequestCurrentStatus(request);

        UserBiddingSessionDetailsResponse biddingSessionDetailsResponse;
        if (tripRequestResponseDTO != null && tripRequestResponseDTO.getTripResponse() != null) {
            try{
                biddingSessionDetailsResponse =
                        biddingService.getActiveBidForUser(
                                tripRequestResponseDTO.getTripResponse().getSessionId(),
                                request.getUserId(),
                                token
                        );

            }catch (Exception ex){
                log.error("{}::getUserTripStatus - Error fetching active bid for userId={}, sessionId={}: {}",
                        CLASS_NAME,
                        request.getUserId(),
                        tripRequestResponseDTO.getTripResponse().getSessionId(),
                        ex.getMessage()
                );
                return null;
            }

            TripCurrentStatusResponseDTO responseDTO = new TripCurrentStatusResponseDTO();
            responseDTO.setTripState(TripState.TRIP_REQUEST);
            responseDTO.setTripRequestStatus(TripRequestStatus.REQUESTED);
            responseDTO.setTripRequest(tripRequestResponseDTO.getTripRequest());
            responseDTO.setTripResponse(tripRequestResponseDTO.getTripResponse());
            responseDTO.setUserActiveBid(biddingSessionDetailsResponse);

            return responseDTO;
        }

        // Check Trip Tracker State
        TripTrackerDTO tripTrackerDTO =
                tripTrackerCurrentStatusServiceImpl.tripStatusById(request);

        if (tripTrackerDTO != null) {
            return buildTripTrackerResponse(tripTrackerDTO);
        }

        return null;
    }

    private TripCurrentStatusResponseDTO getDriverTripStatus(UserTripStatusRequestDTO request, String token) {
        // Check Trip Tracker State
        TripTrackerDTO tripTrackerDTO =
                tripTrackerCurrentStatusServiceImpl.tripStatusById(request);

        if (tripTrackerDTO != null) {
            return buildTripTrackerResponse(tripTrackerDTO);
        }

        List<ActiveBidsResponse> activeBidsResponse;
        try{
            // Get active bids for driver
            activeBidsResponse =
                    biddingService.getActiveBidForDriver(request.getUserId(), token);

        }catch (Exception ex){
            log.error("{}::getDriverTripStatus - Error fetching active bid for userId={}: {}",
                    CLASS_NAME,
                    request.getUserId(),
                    ex.getMessage()
            );
            return null;
        }

        TripCurrentStatusResponseDTO responseDTO = new TripCurrentStatusResponseDTO();
        responseDTO.setDriverActiveBids(activeBidsResponse);

        return responseDTO;
    }

    private TripCurrentStatusResponseDTO buildTripTrackerResponse(TripTrackerDTO tripTrackerDTO) {
        TripCurrentStatusResponseDTO responseDTO = new TripCurrentStatusResponseDTO();

        TripRequest tripRequest =
                tripRequestRepository.findByClientTripRequestId(
                        tripTrackerDTO.getTripRequestId()
                );

        TripRequestDTO tripRequestDTO =
                TripRequestDtoConverter.toDTO(tripRequest);

        tripRequestDTO.setSourceLocation(tripTrackerDTO.getSourceLocation());
        tripRequestDTO.setPickup(tripTrackerDTO.getPickup());
        tripRequestDTO.setStoppages(tripTrackerDTO.getStoppages());
        tripRequestDTO.setDrop(tripRequestDTO.getDrop());
        tripRequestDTO.setDestination(tripRequestDTO.getDestination());

        responseDTO.setTripState(TripState.TRIP_TRACK);
        responseDTO.setTripStatus(tripTrackerDTO.getStatus());
        responseDTO.setTripRequest(tripRequestDTO);
        responseDTO.setSocketMetaData(tripTrackerDTO.getSocketMetadata());
        if(tripTrackerDTO.getStatus() == TripStatus.END) {
            responseDTO.setTripEndResponse(tripTrackerDTO.getTripEndResponse());
        }
        return responseDTO;
    }
}
