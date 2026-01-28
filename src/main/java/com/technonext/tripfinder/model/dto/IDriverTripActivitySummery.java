package com.technonext.tripfinder.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.enam.RatingStatus;
import org.apache.kafka.common.protocol.types.Field;

import java.time.Instant;

public interface IDriverTripActivitySummery {

    String getTripId();
    String getStatus();         // t.status
    String getFormattedDate();   // TO_CHAR(t.paired_at, 'Mon DD') EX: Jan 08
    String getDayOfWeek();       // TO_CHAR(t.paired_at, 'FMDay') EX: Thursday
    String getRideTime();        // TO_CHAR(t.paired_at, 'HH12:MI AM') EX: 10:38 AM
    String getDate();            // TO_CHAR(t.paired_at, 'DD/MM/YY') EX: 08/01/26
    String getFullDisplay();     // TO_CHAR(t.paired_at, 'Mon DD FMDay') EX: Jan 08 Thursday

    Double getFinalFare();
    Instant getPairedAt();
    String getPaymentMethod();

    String getServiceType();
    String getServiceOption();
    String getServiceCategory();
    String getBookingType();
    String getTripType();
    String getScheduleType();

    RatingStatus getRatingByDriverToUser();
    RatingStatus getRatingByUserToDriver();
    Integer getRatingValueByUser();
    Integer getRatingValueByDriver();
    String getRatingId();

}
