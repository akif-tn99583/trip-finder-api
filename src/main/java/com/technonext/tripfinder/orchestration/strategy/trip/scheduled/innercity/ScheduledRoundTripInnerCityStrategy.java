package com.technonext.tripfinder.orchestration.strategy.trip.scheduled.innercity;

import com.technonext.tripfinder.enam.BookingType;
import com.technonext.tripfinder.enam.ScheduleType;
import com.technonext.tripfinder.enam.TripType;
import com.technonext.tripfinder.model.dto.request.TripRequestDTO;
import com.technonext.tripfinder.model.dto.response.NearByParticipantResponseDTO;
import com.technonext.tripfinder.model.dto.response.TripResponseDTO;
import com.technonext.tripfinder.orchestration.annotation.TripStrategyMeta;
import com.technonext.tripfinder.orchestration.strategy.trip.TripStrategy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component("scheduledRoundTripInnerCityStrategy")
@TripStrategyMeta(
        scheduleType = ScheduleType.SCHEDULED,
        bookingType = BookingType.ROUND_TRIP,
        tripType = TripType.INNER_CITY
)
public class ScheduledRoundTripInnerCityStrategy implements TripStrategy {
    @Override
    public TripResponseDTO tripRequestProcess(TripRequestDTO request, String token) {
        TripResponseDTO res = new TripResponseDTO();
        res.setMessage("Processed: Scheduled + RoundTrip + InnerCity");
        return res;
    }

    @Override
    public void tripRequestAddDriverToBidding(TripRequestDTO tripRequest, NearByParticipantResponseDTO event) {

    }

}