package com.technonext.tripfinder.constants;

public class Swagger {
    public static class SuggestionController {
        public static class SaveSuggestedService {
            public static final String CAR = "car";
            public static final String CAR_VALUE = """
                        {
                            "suggested_service_name" : "CAR",
                            "suggested_service_code" : "101",
                            "icon_image" : "https:\\/\\/drive.google.com\\/uc?export=view&id=1s4t8J-1Uz3_9MMv0n-gLG9kR8iHlon1r",
                            "is_admin_boosted" : false,
                            "deep_link" : "",
                            "is_active" : false,
                            "service_category" : "ride",
                            "trip_type" : "inner_city"
                        }
                    """;

            public static final String BIKE = "bike";
            public static final String BIKE_VALUE = """
                        {
                            "suggested_service_name" : "BIKE",
                            "suggested_service_code" : "102",
                            "icon_image" : "https:\\/\\/drive.google.com\\/uc?export=view&id=1Gi85HIJEKDIDOJWcZokmxzMAfhqERjCX",
                            "is_admin_boosted" : false,
                            "deep_link" : "",
                            "is_active" : false,
                            "service_category" : "ride",
                            "trip_type" : "inner_city"
                        }
                    """;

            public static final String CNG = "cng";
            public static final String CNG_VALUE = """
                        {
                            "suggested_service_name" : "CNG",
                            "suggested_service_code" : "103",
                            "icon_image" : "https:\\/\\/drive.google.com\\/uc?export=view&id=1-ibSUHvJ_OUnkr3VZmvBFsPm7QmfnHoK",
                            "is_admin_boosted" : false,
                            "deep_link" : "",
                            "is_active" : false,
                            "service_category" : "ride",
                            "trip_type" : "inner_city"
                        }
                    """;

            public static final String PARCEL = "parcel";
            public static final String PARCEL_VALUE = """
                    {
                        "suggested_service_name" : "PARCEL",
                        "suggested_service_code" : "104",
                        "icon_image" : "https:\\/\\/drive.google.com\\/uc?export=view&id=1LoaRknQhydUqIKpNGi-AS8sLucBUVzC8",
                        "is_admin_boosted" : false,
                        "deep_link" : "",
                        "is_active" : false,
                        "service_category" : "delivery",
                        "trip_type" : "inner_city"
                    }
                    """;

            public static final String RENTAL = "rental";
            public static final String RENTAL_VALUE = """
                    {
                        "suggested_service_name" : "RENTAL",
                        "suggested_service_code" : "105",
                        "icon_image" : "https:\\/\\/drive.google.com\\/uc?export=view&id=1TFWXQVLFqWZHqbefKoTXWQQuUr-A-Eon",
                        "is_admin_boosted" : false,
                        "deep_link" : "",
                        "is_active" : false,
                        "service_category" : "ride",
                        "trip_type" : "inner_city"
                    }
                    """;

            public static final String SCHEDULE = "schedule";
            public static final String SCHEDULE_VALUE = """
                    {
                        "suggested_service_name" : "SCHEDULE",
                        "suggested_service_code" : "106",
                        "icon_image" : "https:\\/\\/drive.google.com\\/uc?export=view&id=1qAX6d4muACiDI4-mns1j59VPOKWsMO0_",
                        "is_admin_boosted" : false,
                        "deep_link" : "",
                        "is_active" : false,
                        "service_category" : "ride",
                        "trip_type" : "intercity"
                    }
                    """;

            public static final String INTERCITY_CAR = "intercity-car";
            public static final String INTERCITY_CAR_VALUE = """
                    {
                        "suggested_service_name" : "INTERCITY_CAR",
                        "suggested_service_code" : "107",
                        "icon_image" : "https:\\/\\/drive.google.com\\/uc?export=view&id=1s4t8J-1Uz3_9MMv0n-gLG9kR8iHlon1r",
                        "is_admin_boosted" : false,
                        "deep_link" : "",
                        "is_active" : false,
                        "service_category" : "ride",
                        "trip_type" : "intercity"
                    }
                    """;

            public static final String INTERCITY_BIKE = "intercity-bike";
            public static final String INTERCITY_BIKE_VALUE = """
                    {
                        "suggested_service_name" : "INTERCITY_BIKE",
                        "suggested_service_code" : "108",
                        "icon_image" : "https:\\/\\/drive.google.com\\/uc?export=view&id=1Gi85HIJEKDIDOJWcZokmxzMAfhqERjCX",
                        "is_admin_boosted" : false,
                        "deep_link" : "",
                        "is_active" : false,
                        "service_category" : "ride",
                        "trip_type" : "intercity"
                    }
                    """;
        }

        public static class UpdateAdminBoost {
            public static final String SUMMARY = "Update admin boost of suggested service mapping";

            public static final String DESCRIPTION = """
                    Update the admin boost flag for a suggested service mapping.
                    
                    1. Service Type-level Admin Boost
                       - Applies to all entries matching a specific service type (e.g., car, bike, cng).
                    
                    2. Service Type & Service Option-level Admin Boost
                       - Applies to entries matching a specific combination of service type and service option
                         (e.g., car + economy, car + premium, bike + economy).
                    
                    Behavior:
                    
                    - If service_option is NOT provided:
                      * The API updates the service type-level boost.
                      * For example, boosting "car" will automatically turn off boost for all other service types like "bike", "cng", etc.
                    
                    - If service_option is provided:
                      * The API updates the service type & service option-level boost.
                      * For example, boosting "bike + economy" will automatically turn off boost for all other type-option combinations,
                        such as "car + premium", "car + economy", etc.
                    
                    Note:
                    Only one service type and one service type–option pair can be admin boosted at any given time.
                    Boosting is mutually exclusive within each category.
                    """;


            public static final String CAR_BOOST_TRUE = "car-true";

            public static final String CAR_BOOST_TRUE_VALUE = """
                        {
                          "service_type": "car",
                          "is_admin_boosted": true
                        }
                    """;


            public static final String BIKE_BOOST_TRUE = "bike-true";

            public static final String BIKE_BOOST_TRUE_VALUE = """
                        {
                          "service_type": "bike",
                          "is_admin_boosted": true
                        }
                    """;


            public static final String CAR_PRIME_BOOST_TRUE = "car-prime-true";

            public static final String CAR_PRIME_BOOST_TRUE_VALUE = """
                        {
                          "service_type": "car",
                          "service_option": "prime",
                          "is_admin_boosted": true
                        }
                    """;


            public static final String BIKE_ECONOMY_BOOST_TRUE = "bike-economy-true";

            public static final String BIKE_ECONOMY_BOOST_TRUE_VALUE = """
                        {
                          "service_type": "bike",
                          "service_option": "economy",
                          "is_admin_boosted": true
                        }
                    """;
        }

        public static class FindListOfSuggestedServiceMappingByAdminBoost {
            public static final String SUMMARY = "Find list of suggested service mapping by admin boost.";

            public static final String DESCRIPTION = """
                    ### Fetching Behavior (`is_service_type_only` flag):
                    - `true`  → Show all results, with service type boosts listed first.
                    - `false` → Show all results, with service type + option boosts listed first.
                    - `null`  → Show all results, prioritizing service type boosts first, then type + option boosts.
                    """;
        }

        public static class SearchSuggestedServiceMapping {
            public static final String SUMMARY = "Search suggested service mapping";

            public static final String DESCRIPTION = """
                    Retrieves list of suggested service mapping filtered by optional query parameters.
                    ### Conditions
                    - If a parameter omitted  → Omitted parameter is not used as a filter but given parameters used
                    as a filter with and logic.
                    - If all the parameter omitted → Fetch all the data.
                    
                    ### Note
                    - Before selecting multiple items in one query parameter, make sure to hold on the ctrl key.
                    - During scrolling, do not hold on the ctrl key.
                    """;
        }

        public static class DeleteSuggestedServiceMapping {
            public static final String SUMMARY = "Delete suggested service mapping";

            public static final String DESCRIPTION = """
                    Delete list of suggested service mapping filtered by optional query parameters.
                    ### Conditions
                    - If a parameter omitted  → Omitted parameter is not used as a filter but given parameters used
                    as a filter with and logic.
                    - If all the parameter omitted → It will throw exception to prevent accidental full table delete.
                    """;
        }
    }
}
