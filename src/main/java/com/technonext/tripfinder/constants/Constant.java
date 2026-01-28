package com.technonext.tripfinder.constants;

public class Constant {
    public static final String USER_ID_REQUIRED = "User Id is required";
    public static final String PICKUP_REQUIRED = "Pickup is required";
    public static final String DROP_REQUIRED = "Drop is required";
    public static final String SOURCE_LOCATION_REQUIRED = "Source location required";
    public static final String DESTINATION_REQUIRED = "Destination required";
    public static final String DRIVER = "driver";

    public static final String DELETED_SUCCESSFULLY = "Deleted Successfully";
    public static final String TRIP_CONFIGURATION_NAME_REQUIRED = "Name is required";
    public static final String TRIP_CONFIGURATION_NOT_FOUND = "Trip configuration not found with id: %d";

    public static final String TRIP_CONFIGURATION_INSERTED_SUCCESSFULLY_FROM_JSON = "Trip Configurations inserted successfully from json file.";
    public static final String TRIP_CONFIGURATION_INSERTION_FAILED_FROM_JSON = "Trip Configurations insertion failed from json file.";

    public static final String TAG_DESCRIPTION_TRIP_CONTROLLER = "API endpoints for trip configuration (like  inner_city -> ondemand -> bodyrent -> ride -> car -> economy : { \"multiplier\": 1.8, \"minimum_hours\": 4 })";
    public static final String TAG_NAME_TRIP_CONFIGURATION_CONTROLLER = "Trip Configuration";

    public static final String REQUEST_SUCCESSFUL = "Request successful";

    public static final String NOT_FOUND = "not found";

    public static final String LOCATION_SERVICE = "location-service";
    public static final String USER_SERVICE = "user-service";
    public static final String DRIVER_SERVICE = "driver-service";
    public static final String ENDPOINT_TRIP_TYPE = "trip-type";
    public static final String ENDPOINT_CITY_CODE_NAME = "city-code-name";
    public static final String ZONE = "zone";
    public static final String TRIP_DISTANCE = "location-history";
    public static final String PROMO_SERVICE = "promo-service";
    public static final String ENDPOINT_SEARCH_PROMO = "search-promo";
    public static final String ENDPOINT_SERVICE_TYPE_OPTION = "service-type-option";
    public static final String ENDPOINT_SERVICE_PREFERENCES = "service-preferences";
    public static final String ENDPOINT_USER_DETAILS = "user-details";
    public static final String ENDPOINT_DRIVER_DETAILS = "driver-details";
    public static final String FARE_SERVICE = "fare-service";
    public static final String SEARCH_FARE = "search-fare";
    public static final String FINAL_FARE = "final-fare";
    public static final String CHANGE_DESTINATION_FARE = "change-destination-fare";
    public static final String BIDDING_SERVICE = "bidding-service";
    public static final String CREATE_BIDDING_SESSION = "create-bidding-session";
    public static final String ADD_DRIVER_TO_BIDDING_SESSION = "add-driver-to-bidding-session";
    public static final String TRIP_CANCEL = "trip-cancel";
    public static final String ACTIVE_USER_BID = "active-user-bid";
    public static final String ACTIVE_DRIVER_BID = "acive-driver-bid";
    public static final String ETA_SERVICE = "eta-service";
    public static final String SEARCH_ETA = "search-eta";
    public static final String REQUEST_ETA = "request-eta";
    public static final String ETA_WITH_POLYLINE = "eta-with-polyline";
    public static final String DPE_SERVICE = "dpe-service";
    public static final String RANK_DRIVERS = "rank-drivers";
    public static final String MAP_SERVICE = "map-service";
    public static final String ENDPOINT_POLYLINE = "polyline";
    public static final String WALLET_SERVICE = "wallet-service";
    public static final String CREATE_TRANSACTION = "create-transaction";
    public static final String CANCELLATION_FEE = "cancellation-fee";
    public static final String CHAT_SERVICE = "chat-service";
    public static final String CHAT_SESSION_OPEN = "chat-open";
    public static final String CHAT_SESSION_CLOSE = "chat-close";


    public static final String HTTP_OK_CODE = "200";
    public static final String HTTP_INTERNAL_SERVER_ERROR_CODE = "500";
    public static final String HTTP_OK_DESCRIPTION = REQUEST_SUCCESSFUL;
    public static final String HTTP_INTERNAL_SERVER_ERROR = "Internal server error";
    public static final String MEDIA_TYPE_JSON = "application/json";

    public final static String USER_KEY_PREFIX = "user";
    public final static String DRIVER_KEY_PREFIX = "driver";
    public final static String ADMIN_KEY_PREFIX = "admin";

    public static final String PREFIX_BLACKLIST = ":blacklisted:";
}
