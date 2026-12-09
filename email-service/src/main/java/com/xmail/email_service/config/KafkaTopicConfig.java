package com.xmail.email_service.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    public static final String EMAIL_REQUESTED_TOPIC = "email.requested";

    @Bean
    public NewTopic emailRequestTopic() {
        return TopicBuilder.name(EMAIL_REQUESTED_TOPIC).partitions(3)
                .replicas(1).build();
    }


}
