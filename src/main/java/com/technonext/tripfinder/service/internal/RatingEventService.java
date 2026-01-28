package com.technonext.tripfinder.service.internal;

import com.technonext.tripfinder.model.dto.RatingSubmittedEvent;

public interface RatingEventService {
     void userRatingEvent(RatingSubmittedEvent ratingSubmittedEvent);
     void driverRatingEvent(RatingSubmittedEvent ratingSubmittedEvent);

}
