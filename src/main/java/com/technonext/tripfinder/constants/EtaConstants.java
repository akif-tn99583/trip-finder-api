package com.technonext.tripfinder.constants;

public final class EtaConstants {

    public static final double MIN_MOVEMENT_METERS = 15.0;
    public static final double ARRIVAL_RADIUS_METERS = 20.0;

    public static final long STOP_THRESHOLD_SECONDS = 90;
    public static final double STOP_DECAY_RATE = 0.15;

    public static final double ETA_BUFFER = 0.10;

    public static final double MAX_ROUTE_DEVIATION_METERS = 200;
    public static final long MAX_IDLE_BEFORE_RECALCULATION = 180;

    private EtaConstants() {}
}
