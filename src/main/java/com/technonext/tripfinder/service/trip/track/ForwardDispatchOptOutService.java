package com.technonext.tripfinder.service.trip.track;

import com.technonext.tripfinder.model.dto.request.ForwardDispatchOptOutRequestDTO;
import com.technonext.tripfinder.model.dto.response.ForwardDispatchOptOutResponseDTO;

public interface ForwardDispatchOptOutService {
    ForwardDispatchOptOutResponseDTO optOutFromForwardDispatch(
            ForwardDispatchOptOutRequestDTO request);
}
