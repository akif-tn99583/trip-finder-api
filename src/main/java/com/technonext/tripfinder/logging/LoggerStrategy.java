package com.technonext.tripfinder.logging;

public interface LoggerStrategy {

//    /**
//     * Log the start of a method (optional, can include args)
//     */
//    void logStart(String className, String methodName, Object[] args);
//
//    /**
//     * Log the end of a method with result and duration
//     */
//    void logEnd(String className, String methodName, Object result, long duration);

    /**
     * Log an error along with exception details and request arguments
     */
    void logError(String className, String methodName, Throwable ex, Object[] args);

    /**
     * Log request payload in JSON format
     */
    void logRequestPayload(String className, String methodName, Object[] args);

    /**
     * Log response payload in JSON format
     */
    void logResponsePayload(String className, String methodName, Object result);
}
