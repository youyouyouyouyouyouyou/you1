package com.example.apollo.admin.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@RequiredArgsConstructor
public class NotifyBridge {

    private final RestClient restClient = RestClient.create();

    public void notifyConfigService(String baseUrl, String appId, String clusterName, String namespaceName) {
        restClient.post()
                .uri(baseUrl + "/configs/admin/notify")
                .body(new NotifyRequest(appId, clusterName, namespaceName))
                .retrieve()
                .toBodilessEntity();
    }

    private record NotifyRequest(String appId, String clusterName, String namespaceName) {}
}
