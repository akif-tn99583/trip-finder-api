package com.technonext.tripfinder.orchestration.strategy.trip.on_demand.intercity;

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
@Component("onDemandBodyRentIntercityStrategy")
@TripStrategyMeta(
        scheduleType = ScheduleType.ON_DEMAND,
        bookingType = BookingType.BODY_RENT,
        tripType = TripType.INTERCITY
)
public class OnDemandBodyRentIntercityStrategy implements TripStrategy {
    @Override
    public TripResponseDTO tripRequestProcess(TripRequestDTO request, String token) {
        TripResponseDTO res = new TripResponseDTO();
        res.setMessage("Processed: OnDemand + BodyRent + Intercity");
        return res;
    }

    @Override
    public void tripRequestAddDriverToBidding(TripRequestDTO tripRequest, NearByParticipantResponseDTO event) {

    }

}