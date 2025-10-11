package com.example.apollo.client;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "apollo.lite")
public class ApolloLiteProperties {
    private String appId;
    private String cluster = "default";
    private String namespace = "application";
    private String configServiceUrl = "http://localhost:8080";
    private long longPollTimeoutMs = 60000;
}
