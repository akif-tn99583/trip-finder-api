package com.technonext.tripfinder.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.enam.RatingStatus;

import java.time.Instant;

public interface IUserTripActivityProjection {

    String getTripId();
    String getStatus();

//    String getFormattedDate();   // DD Mon
//    String getDayOfWeek();       // FMDay
//    String getRideTime();        // HH12:MI AM
//    String getDate();            // DD/MM/YY
//    String getDisplayDate();     // Mon DD FMDay

    Double getFinalFare();
    Instant getPairedAt();

    String getPaymentMethod();

    String getServiceType();
    String getServiceOption();
    String getServiceCategory();
    String getBookingType();
    String getTripType();
    String getScheduleType();

    String getAddress();
    String getGeocodeName();
    String getRatingByDriverToUser();
    String getRatingByUserToDriver();
    String getRatingId();

}
