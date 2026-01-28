package com.technonext.tripfinder.config;

import lombok.Data;
import org.apache.kafka.common.protocol.types.Field;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "kafka")
public class KafkaProperties {

    private Topics topics;
    private Groups groups;

    @Data
    public static class Topics {
        private String tripSearch;
        private String tripCancel;
        private String tripEvents;
        private String tripEnd;
        private String tripRequestParticipantStatus;
        private String driverSearch;
        private String driverFound;
        private String searchDecision;
        private String onTripDriverLocation;
        private String pushNotification;
        private String tripEtaUpdateEvents;
    }

    @Data
    public static class Groups {
        private String tripSearch;
    }
}
