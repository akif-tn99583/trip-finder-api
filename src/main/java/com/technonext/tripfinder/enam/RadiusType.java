// Package: com.technonext.tripfinder.enam
// NOTE: Following existing naming convention "enam" instead of "enums"

package com.technonext.tripfinder.enam;

/**
 * Represents the different types of radius calculations for trip operations.
 * Used in the Get Radius API to determine arrived, nearby, and cancel radius values.
 */
public enum RadiusType {
    /**
     * Radius to determine when driver has arrived at pickup location
     */
    ARRIVED,

    /**
     * Radius to determine when driver is nearby to pickup location
     */
    NEARBY,

    /**
     * Radius within which trip cancellation is allowed/restricted
     */
    CANCEL
}