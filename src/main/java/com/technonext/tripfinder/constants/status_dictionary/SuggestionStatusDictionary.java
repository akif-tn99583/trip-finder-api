package com.technonext.tripfinder.constants.status_dictionary;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum SuggestionStatusDictionary implements CommonStatusProperties {
    // Status code: (service_code + controller_code + message_serial_number + success/error) EX: 127-003-0001-0
    // Success code & messages
    FETCH_ALL_SUGGESTED_SERVICE_SUCCESS(        "127-005-0001-0", "All suggested services fetched successfully"),
    FETCH_SUGGESTED_SERVICE_BY_ID_SUCCESS(      "127-005-0002-0", "Suggested service fetched successfully"),
    CREATE_SUGGESTED_SERVICE_SUCCESS(           "127-005-0003-0", "Suggested service created successfully"),
    UPDATE_SUGGESTED_SERVICE_SUCCESS(           "127-005-0005-0", "Suggested service updated successfully"),
    UPDATE_ADMIN_BOOSTED_FLAG_FOR_SERVICE_TYPE( "127-005-0006-0", "Admin boost for service type updated successfully"),
    UPDATE_ADMIN_BOOSTED_FLAG_FOR_SUGGESTED_SERVICE("127-005-0007-0", "Admin boost for suggested service updated successfully"),
    DELETE_SUGGESTED_SERVICE_SUCCESS(           "127-005-0008-0", "Suggested service deleted successfully"),
    GET_SUGGESTED_SERVICE_OPTION_SUCCESS(       "127-005-0009-0", "Get suggested service options successfully"),
    CREATE_SUGGESTED_TYPE_OPTION_SUCCESS(       "127-005-0010-0", "Create suggested type options successfully"),
    GET_SUGGESTED_TYPE_OPTION_SUCCESS(          "127-005-0011-0", "Get suggested type options successfully"),
    GET_SERVICE_PREFERENCES_SUCCESS(            "127-005-0012-0", "Get Service Preferences successfully"),
    GET_SUGGESTED_SERVICE_PROMO_SUCCESS(        "127-005-0013-0", "Get Suggested service wise promotion successfully"),
    SEARCH_SUGGESTED_SERVICE_SUCCESS(           "127-005-0014-0", "Get Suggested service successfully"),
    DELETE_SUGGESTED_SERVICE_MAPPING_SUCCESS(   "127-005-0015-0", "Suggested service mapping deleted successfully"),

    // Error code & messages
    MINIMUM_FILTER_FOR_DELETE_ERROR(  "127-005-0001-1", "At least one filter must be provided for delete"),
    NO_MAPPING_FOUND_FOR_DELETE_ERROR(  "127-005-0002-1", "No mappings found for provided filters."),
    NO_MAPPING_FOUND_FOR_SERVICE_TYPE_ERROR(  "127-005-0003-1", "No mappings found for serviceType: "),
    SUGGESTED_SERVICE_NOT_FOUND_BY_ID_ERROR(  "127-005-0004-1", "Suggested Service not found by given id"),
    SUGGESTED_SERVICE_NOT_FOUND_BY_CODE_ERROR(  "127-005-0005-1", "Suggested service not found by code");

    private final String statusCode;
    private final String message;

}
