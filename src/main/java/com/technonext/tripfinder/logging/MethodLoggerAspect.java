package com.technonext.tripfinder.logging;

import com.technonext.tripfinder.logging.impl.LoggingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

@Aspect
@Component
@RequiredArgsConstructor
@Slf4j
public class MethodLoggerAspect {

    private final LoggingService loggingService;

    // Pointcut for all service methods
    @Pointcut("execution(* com.technonext.tripfinder..service..*(..))")
    public void serviceMethods() {}

    @Around("serviceMethods()")
    public Object logExecution(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = signature.getName();
        Object[] args = joinPoint.getArgs();

        // ⚡ Always log request first
        loggingService.logRequestPayload(className, methodName, args);

        Object result;
        long startTime = System.currentTimeMillis();

        try {
            result = joinPoint.proceed(); // execute actual method

            // Only log response if successful
            long duration = System.currentTimeMillis() - startTime;
            loggingService.logResponsePayload(className, methodName, result);
            log.info("⏱ Duration: {} ms", duration);

        } catch (Throwable ex) {
            // log error along with the request payload
            loggingService.logError(className, methodName, ex, args);
            throw ex; // rethrow to maintain behavior
        }

        return result;
    }
}
