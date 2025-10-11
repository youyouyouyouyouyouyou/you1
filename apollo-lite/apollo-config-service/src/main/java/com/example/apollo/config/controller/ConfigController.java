package com.example.apollo.config.controller;

import com.example.apollo.common.entity.NamespaceInfo;
import com.example.apollo.common.entity.Release;
import com.example.apollo.common.repository.NamespaceInfoRepository;
import com.example.apollo.common.repository.ReleaseRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.async.DeferredResult;

import java.time.Duration;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import com.example.apollo.config.service.NotificationService;

@RestController
@RequestMapping("/configs")
@RequiredArgsConstructor
public class ConfigController {

    private final NamespaceInfoRepository namespaceInfoRepository;
    private final ReleaseRepository releaseRepository;
    private final NotificationService notificationService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @GetMapping(value = "/{appId}/{clusterName}/{namespaceName}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ReleaseResponse> getConfigs(@PathVariable String appId,
                                                      @PathVariable String clusterName,
                                                      @PathVariable String namespaceName,
                                                      @RequestParam(required = false) String releaseKey) throws Exception {
        NamespaceInfo ns = namespaceInfoRepository
                .findByAppIdAndClusterNameAndNamespaceName(appId, clusterName, namespaceName)
                .orElseThrow(() -> new IllegalArgumentException("Namespace not found"));
        Release latest = releaseRepository.findTopByNamespaceIdOrderByIdDesc(ns.getId())
                .orElseThrow(() -> new IllegalStateException("No release"));
        if (releaseKey != null && releaseKey.equals(latest.getReleaseKey())) {
            return ResponseEntity.status(304).build();
        }
        Map<String, String> cfg = objectMapper.readValue(latest.getConfigurations(), new TypeReference<>(){});
        return ResponseEntity.ok(new ReleaseResponse(appId, clusterName, namespaceName, latest.getReleaseKey(), cfg));
    }

    @GetMapping("/notifications/v2")
    public DeferredResult<ResponseEntity<NotificationResponse>> notifications(@RequestParam String appId,
                                                                              @RequestParam String cluster,
                                                                              @RequestParam String namespaceName,
                                                                              @RequestParam Long notificationId) {
        DeferredResult<ResponseEntity<NotificationResponse>> result = new DeferredResult<>(Duration.ofSeconds(60).toMillis());
        String key = String.join("|", appId, cluster, namespaceName);
        Runnable callback = () -> result.setResult(ResponseEntity.ok(new NotificationResponse(namespaceName, notificationId + 1)));
        notificationService.subscribe(key, callback);
        result.onTimeout(() -> {
            notificationService.unsubscribe(key, callback);
            result.setResult(ResponseEntity.noContent().build());
        });
        result.onCompletion(() -> notificationService.unsubscribe(key, callback));
        return result;
    }

    @PostMapping("/admin/notify")
    public ResponseEntity<Void> notifyChange(@RequestBody @Validated NotifyRequest request) {
        String key = String.join("|", request.getAppId(), request.getClusterName(), request.getNamespaceName());
        notificationService.notifyAndBroadcast(key);
        return ResponseEntity.accepted().build();
    }

    @Data
    public static class ReleaseResponse {
        private final String appId;
        private final String cluster;
        private final String namespaceName;
        private final String releaseKey;
        private final Map<String, String> configurations;
    }

    @Data
    public static class NotificationResponse {
        private final String namespaceName;
        private final Long notificationId;
    }

    @Data
    public static class NotifyRequest {
        private String appId;
        private String clusterName;
        private String namespaceName;
    }
}
