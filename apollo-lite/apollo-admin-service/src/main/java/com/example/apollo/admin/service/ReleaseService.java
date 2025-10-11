package com.example.apollo.admin.service;

import com.example.apollo.common.entity.Item;
import com.example.apollo.common.entity.NamespaceInfo;
import com.example.apollo.common.entity.Release;
import com.example.apollo.common.entity.ReleaseHistory;
import com.example.apollo.common.repository.ItemRepository;
import com.example.apollo.common.repository.NamespaceInfoRepository;
import com.example.apollo.common.repository.ReleaseHistoryRepository;
import com.example.apollo.common.repository.ReleaseRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ReleaseService {

    private final NamespaceInfoRepository namespaceInfoRepository;
    private final ItemRepository itemRepository;
    private final ReleaseRepository releaseRepository;
    private final ReleaseHistoryRepository releaseHistoryRepository;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final NotifyBridge notifyBridge;
    @org.springframework.beans.factory.annotation.Value("${config.service.url:http://localhost:8080}")
    private String configServiceUrl;

    @Transactional
    public Release publish(String appId, String clusterName, String namespaceName) {
        NamespaceInfo ns = namespaceInfoRepository
                .findByAppIdAndClusterNameAndNamespaceName(appId, clusterName, namespaceName)
                .orElseThrow(() -> new IllegalArgumentException("Namespace not found"));

        List<Item> items = itemRepository.findByNamespaceId(ns.getId());
        Map<String, String> map = new HashMap<>();
        for (Item item : items) {
            map.put(item.getKey(), item.getValue());
        }
        String json;
        try {
            json = objectMapper.writeValueAsString(map);
        } catch (Exception e) {
            throw new IllegalStateException("Serialize config failed", e);
        }

        Release release = Release.builder()
                .namespaceId(ns.getId())
                .configurations(json)
                .releaseKey(UUID.randomUUID().toString())
                .isAbandoned(false)
                .build();
        release = releaseRepository.save(release);

        ReleaseHistory history = ReleaseHistory.builder()
                .namespaceId(ns.getId())
                .operation("publish")
                .releaseId(release.getId())
                .build();
        releaseHistoryRepository.save(history);

        // notify Config Service for long-poll wakeup
        notifyBridge.notifyConfigService(configServiceUrl, appId, clusterName, namespaceName);

        return release;
    }
}
