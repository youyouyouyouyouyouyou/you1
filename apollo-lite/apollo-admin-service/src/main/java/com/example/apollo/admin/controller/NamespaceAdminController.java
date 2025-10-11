package com.example.apollo.admin.controller;

import com.example.apollo.common.entity.Item;
import com.example.apollo.common.entity.NamespaceInfo;
import com.example.apollo.common.enums.ConfigFormat;
import com.example.apollo.common.repository.ItemRepository;
import com.example.apollo.common.repository.NamespaceInfoRepository;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/ns")
@RequiredArgsConstructor
public class NamespaceAdminController {

    private final NamespaceInfoRepository namespaceRepo;
    private final ItemRepository itemRepo;

    @PostMapping
    public ResponseEntity<NamespaceInfo> create(@RequestBody CreateNs req) {
        NamespaceInfo ns = NamespaceInfo.builder()
                .appId(req.getAppId())
                .clusterName(req.getClusterName())
                .namespaceName(req.getNamespaceName())
                .format(req.getFormat())
                .isPublic(false)
                .build();
        return ResponseEntity.ok(namespaceRepo.save(ns));
    }

    @PostMapping("/{namespaceId}/items")
    @Transactional
    public ResponseEntity<Item> upsertItem(@PathVariable Long namespaceId, @RequestBody UpsertItem req) {
        Item item = Item.builder()
                .namespaceId(namespaceId)
                .key(req.getKey())
                .value(req.getValue())
                .comment(req.getComment())
                .build();
        return ResponseEntity.ok(itemRepo.save(item));
    }

    @GetMapping("/{namespaceId}/items")
    public ResponseEntity<List<Item>> listItems(@PathVariable Long namespaceId) {
        return ResponseEntity.ok(itemRepo.findByNamespaceId(namespaceId));
    }

    @Data
    public static class CreateNs {
        @NotBlank
        private String appId;
        @NotBlank
        private String clusterName;
        @NotBlank
        private String namespaceName;
        private ConfigFormat format = ConfigFormat.PROPERTIES;
    }

    @Data
    public static class UpsertItem {
        @NotBlank
        private String key;
        @NotBlank
        private String value;
        private String comment;
    }
}
