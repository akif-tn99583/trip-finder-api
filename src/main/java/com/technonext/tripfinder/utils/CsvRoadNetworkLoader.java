package com.technonext.tripfinder.utils;

import com.technonext.tripfinder.model.dto.LatLng;
import com.technonext.tripfinder.utils.TripDistanceCalculator;
import com.technonext.tripfinder.utils.matching.MapMatchingConfig;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

@Slf4j
@Service
public class CsvRoadNetworkLoader {

    @Value("${road.network.nodes.path:data/nodes.csv}")
    private String nodesPath;

    @Value("${road.network.edges.path:data/edges.csv}")
    private String edgesPath;

    @Value("${road.network.enabled:true}")
    private boolean enabled;

    @Value("${map.matching.candidate-radius-meters:50.0}")
    private double candidateRadius;

    @Value("${map.matching.max-candidates-per-point:10}")
    private int maxCandidates;

    @Value("${map.matching.gps-std-dev-meters:10.0}")
    private double gpsStdDev;

    @Value("${map.matching.transition-beta-meters:20.0}")
    private double transitionBeta;

    @Getter
    private TripDistanceCalculator calculator;

    @Getter
    private boolean loaded = false;

    @PostConstruct
    public void loadRoadNetwork() {
        if (!enabled) {
            log.warn("Road network loading disabled");
            calculator = new TripDistanceCalculator();
            return;
        }

        log.info("Loading Road Network from CSV");
        log.info("Nodes path: {}", nodesPath);
        log.info("Edges path: {}", edgesPath);

        // Create config with values from application.yml
        MapMatchingConfig config = MapMatchingConfig.builder()
                .candidateRadiusMeters(candidateRadius)
                .maxCandidatesPerPoint(maxCandidates)
                .gpsStdDevMeters(gpsStdDev)
                .transitionBetaMeters(transitionBeta)
                .build();

        log.info("Map matching config: radius={}m, maxCandidates={}, gpsStdDev={}m, beta={}m",
                candidateRadius, maxCandidates, gpsStdDev, transitionBeta);

        calculator = new TripDistanceCalculator(config);

        try {
            loaded = true;
        } catch (Exception e) {

            calculator = new TripDistanceCalculator();
        }
    }
}
