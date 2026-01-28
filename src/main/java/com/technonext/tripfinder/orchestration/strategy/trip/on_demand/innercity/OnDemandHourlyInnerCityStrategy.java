package com.technonext.tripfinder.orchestration.strategy.trip.on_demand.innercity;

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
@Component("onDemandHourlyInnerCityStrategy")
@TripStrategyMeta(
        scheduleType = ScheduleType.ON_DEMAND,
        bookingType = BookingType.HOURLY,
        tripType = TripType.INNER_CITY
)
public class OnDemandHourlyInnerCityStrategy implements TripStrategy {
    @Override
    public TripResponseDTO tripRequestProcess(TripRequestDTO request, String token) {
        TripResponseDTO res = new TripResponseDTO();
        res.setMessage("Processed: OnDemand + Hourly + InnerCity");
        return res;
    }

    @Override
    public void tripRequestAddDriverToBidding(TripRequestDTO tripRequest, NearByParticipantResponseDTO event) {

    }


}