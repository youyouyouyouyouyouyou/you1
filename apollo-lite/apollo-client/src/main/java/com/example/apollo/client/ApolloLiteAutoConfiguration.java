package com.example.apollo.client;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@AutoConfiguration
@EnableConfigurationProperties(ApolloLiteProperties.class)
@Slf4j
public class ApolloLiteAutoConfiguration {

    @Bean
    @Primary
    public ApolloLiteClient apolloLiteClient(ApolloLiteProperties props, ConfigurableEnvironment env) {
        return new ApolloLiteClient(props, env);
    }

    public static class ApolloLiteClient {
        private final ApolloLiteProperties props;
        private final ConfigurableEnvironment env;
        private final RestClient restClient = RestClient.create();
        private final ObjectMapper mapper = new ObjectMapper();
        private volatile String currentReleaseKey;

        public ApolloLiteClient(ApolloLiteProperties props, ConfigurableEnvironment env) {
            this.props = props;
            this.env = env;
            initialLoad();
            startLongPolling();
        }

        private void initialLoad() {
            try {
                Map<String, Object> map = fetchConfigs(null);
                if (map != null) {
                    injectIntoEnvironment(map);
                }
            } catch (Exception e) {
                log.warn("Initial config load failed", e);
            }
        }

        private void startLongPolling() {
            CompletableFuture.runAsync(() -> {
                while (true) {
                    try {
                        var resp = restClient.get()
                                .uri(props.getConfigServiceUrl() + "/configs/notifications/v2?appId=" + props.getAppId() +
                                        "&cluster=" + props.getCluster() +
                                        "&namespaceName=" + props.getNamespace() +
                                        "&notificationId=0")
                                .retrieve()
                                .toBodilessEntity();
                        if (resp.getStatusCode().is2xxSuccessful()) {
                            Map<String, Object> map = fetchConfigs(currentReleaseKey);
                            if (map != null) injectIntoEnvironment(map);
                        }
                    } catch (Exception e) {
                        log.debug("Long poll error", e);
                        try { Thread.sleep(Duration.ofSeconds(5).toMillis()); } catch (InterruptedException ignored) {}
                    }
                }
            });
        }

        private Map<String, Object> fetchConfigs(String releaseKey) throws Exception {
            var url = props.getConfigServiceUrl() + "/configs/" + props.getAppId() + "/" + props.getCluster() + "/" + props.getNamespace();
            if (releaseKey != null) {
                url = url + "?releaseKey=" + java.net.URLEncoder.encode(releaseKey, java.nio.charset.StandardCharsets.UTF_8);
            }
            var req = restClient.get().uri(url).retrieve();
            var entity = req.toEntity(String.class);
            if (entity.getStatusCode().value() == 304) {
                return null;
            }
            Map<String, Object> body = mapper.readValue(entity.getBody(), new TypeReference<Map<String, Object>>(){});
            this.currentReleaseKey = (String) body.get("releaseKey");
            Map<String, Object> configurations = (Map<String, Object>) body.get("configurations");
            return configurations;
        }

        private void injectIntoEnvironment(Map<String, Object> map) {
            Map<String, Object> source = new HashMap<>(map);
            var ps = env.getPropertySources();
            if (ps.contains("apollo-lite")) {
                ps.replace("apollo-lite", new MapPropertySource("apollo-lite", source));
            } else {
                ps.addFirst(new MapPropertySource("apollo-lite", source));
            }
            log.info("Apollo-lite injected {} properties", source.size());
        }
    }
}
