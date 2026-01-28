package com.technonext.tripfinder.orchestration.resolver;

import com.technonext.tripfinder.model.dto.request.TripRequestDTO;
import com.technonext.tripfinder.orchestration.identifier.StrategyIdentifier;
import com.technonext.tripfinder.orchestration.annotation.TripStrategyMeta;
import com.technonext.tripfinder.orchestration.strategy.trip.TripStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
public class TripStrategyResolver {

    private final Map<StrategyIdentifier, TripStrategy> strategyMap = new HashMap<>();

    @Autowired
    public TripStrategyResolver(List<TripStrategy> strategies) {

        for (TripStrategy strategy : strategies) {

            //TripStrategyMeta meta = strategy.getClass().getSuperclass().getAnnotation(TripStrategyMeta.class);
            Class<?> targetClass = AopUtils.getTargetClass(strategy);
            log.info("Target class: {}", targetClass.getName());

            TripStrategyMeta meta = targetClass.getAnnotation(TripStrategyMeta.class);
            if (meta != null) {
                log.info("Strategy with @TripStrategyMeta: " + strategy.getClass().getSuperclass().getName());
            }else{
                log.info("Skipping strategy without @TripStrategyMeta: " + strategy.getClass().getSuperclass().getName());
                continue;
            }

            StrategyIdentifier id = new StrategyIdentifier(
                    meta.scheduleType(),
                    meta.bookingType(),
                    meta.tripType()
            );

            strategyMap.put(id, strategy);
        }
    }

    public TripStrategy resolve(TripRequestDTO req) {

        StrategyIdentifier id = new StrategyIdentifier(
                req.getTripDetails().getService().getScheduleType(),
                req.getTripDetails().getService().getBookingType(),
                req.getTripDetails().getService().getTripType()
        );

        TripStrategy strategy = strategyMap.get(id);

        if (strategy == null) {
            throw new IllegalArgumentException("No strategy found for: " + id);
        }

        return strategy;
    }
}

