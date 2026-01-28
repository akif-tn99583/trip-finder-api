package com.technonext.tripfinder.constants;

public class ApiLinks {
    public final static String API_VERSION = "/api/v1";
    public static final String SERVICE_TYPE_OPTIONS = "/service-type-options";
    public static final String SUGGESTED_SERVICE = "/suggested-service";
    public static final String UPDATE_SUGGESTED_SERVICE = "/suggested-service/{id}";
    public static final String GET_SUGGESTED_SERVICE = "/suggested-service/{id}";
    public static final String DELETE_SUGGESTED_SERVICE = "/suggested-service/{id}";
    public static final String SUGGESTED_SERVICE_MAPPING = "/suggested-service-mapping";
    public static final String SUGGESTED_SERVICE_MAPPING_SEARCH = "/suggested-service-mapping/search";
    public static final String ADMIN_BOOST = "/suggested-service-mapping/admin-boost";
    public static final String ADMIN_BOOST_SUGGESTED_SERVICE = "/suggested-service/admin-boost";
    public static final String SERVICE_PREFERENCES = "{userId}/service-preferences";
    public static final String USER_DETAILS = "users/{userId}";
    public static final String DRIVER_DETAILS = "driver-details";
    public static final String GET_AVAILABLE_PROMO = "get-available-promos";


    public static final String ADD_TRIP_CONFIGURATION = "/trip-configuration";
    public static final String ADD_TRIP_CONFIGURATION_BULK_ENTRY_FROM_JSON_FILE = "/trip-configuration/json";
    public static final String GET_TRIP_CONFIGURATION = "/trip-configuration/{id}";
    public static final String GET_TRIP_CONFIGURATION_ROOTS = "/trip-configuration-roots";
    public static final String UPDATE_TRIP_CONFIGURATION = "/trip-configuration/{id}";
    public static final String SEARCH_TRIP_CONFIGURATION = "/trip-configuration";
    public static final String TRIP_CONFIGURATION_OPTIONS = "/options";
    public static final String DELETE_TRIP_CONFIGURATION = "/trip-configuration/{id}";

    public final static String TRIP_REQUEST = "/trip/request";
    public final static String TRIP_SEARCH = "/trip/search";
    public final static String PARTICIPANT_STATUS = "/trip/request/participant-status";
    public final static String CANCEL_TRIP_REQUEST = "/trip-request/cancel";
    public final static String TRIP_REQUEST_CURRENT_STATUS = "/trip-request/current-status";
    public final static String STILL_SEARCH_PARTICIPANT = "/trip-request/still-search-participant";
    public final static String  FORWARD_DISPATCH_STOP = "/forward-dispatch/stop";

    public final static String TRIP_STATUS_GO_TO_PICKUP = "/trip-status/go-to-pickup";
    public final static String TRIP_STATUS_ARRIVED = "/trip-status/arrived";
    public final static String TRIP_STATUS_START = "/trip-status/start";
    public final static String TRIP_STATUS_STOPPAGE = "/trip-status/stoppage";
    public final static String TRIP_STATUS_END = "/trip-status/end";
    public final static String TRIP_STATUS_CASH_COLLECTED = "/trip-status/cash-collected";
    public final static String TRIP_CURRENT_STATUS_BY_PARTICIPANT = "/trip/current-status";
    public final static String TRIP_STATUS = "/trip-status";
    public final static String TRIP_TRACK = "/trip/{tripId}";
    public final static String TRIP_STATUS_CANCEL_RADIUS = "/trip-status/radius";
    public final static String TRIP_STATUS_CANCEL = "/trip-status/{tripId}/cancel";
    public final static String TRIP_CHANGE_DESTINATION = "/trip-status/change-destination";
    public final static String TRIP_CHANGE_DESTINATION_CONFIRM = "/trip-status/change-destination/confirm";
    public static final String ENDPOINT_LOCATION_HISTORY = "/api/v1/location/history/participant";
    public static final String CHAT_SESSION_OPEN = "/chat/session/open";
    public static final String CHAT_SESSION_CLOSE = "/chat/session/close";
    public static final String TRIP_ONGOING_STATUS = "/trip/ongoing-status";

    public static final String TRIP_ACTIVITY_BY_USER = "/trip-activity/user/{userId}";
    public static final String TRIP_ACTIVITY_BY_DRIVER = "/trip-activity/driver/{driverId}";
    public static final String DRIVER_TRIP_ACTIVITY_BY_TRIP_ID = "/trip-activity-details/driver/{tripId}";
    public static final String USER_TRIP_ACTIVITY_BY_TRIP_ID = "/trip-activity-details/user/{tripId}";
    public static final String TRIP_ACTIVITY_SUMMERY_BY_DRIVER = "/trip-activity/summery/driver/{driverId}";
    public static final String TRIP_ACTIVITY_SUMMERY_BY_USER = "/trip-activity/summery/user/{userId}";

}
