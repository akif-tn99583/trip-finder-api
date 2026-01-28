package com.technonext.tripfinder.config;

import lombok.AllArgsConstructor;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
@AllArgsConstructor
public class KafkaTopicConfig {

    private final KafkaProperties kafkaProperties;

    @Bean
    public NewTopic tripSearchTopic() {
        return TopicBuilder.name(kafkaProperties.getTopics().getTripSearch())
                .partitions(1)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic tripRequestCancelTopic() {
        return TopicBuilder.name(kafkaProperties.getTopics().getTripCancel())
                .partitions(1)
                .replicas(1)
                .build();
    }


}

