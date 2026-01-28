package com.technonext.tripfinder.publishers;

import com.technonext.tripfinder.model.dto.request.NearbyParticipantRequestDTOV2;

public interface NearByParticipantPublisher {
    void publish(String tripRequestId, NearbyParticipantRequestDTOV2 dto);
}
