package com.technonext.tripfinder.enam;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum PushNotificationTemplate {

    STOPPAGE_CHANGED("Stoppage Change", "User Changed a Stoppage"),
    DRIVER_REACHED("Driver at Pick Up", "Your driver reached pick up point"),
    TRIP_STARTED("Trip Started", "Your trip has started, heading to destination"),
    TRIP_FINISHED("Trip Ended", "Your current trip has ended, Thank you for your ride"),
    TRIP_CANCELLED("Trip Cancelled", "Your request has been Cancelled"),
    USER_CANCELLED_TRIP_AFTER_TAG("Ride Cancel!", "Your Ride has been cancelled by User"),
    USER_ACCEPTED_BID("Offer accepted!", "User accepted your offer"),
    SEARCHING_DRIVER("Looking For Driver!", "We are searching for drivers nearby");



    private final String title;
    private final String body;
}
