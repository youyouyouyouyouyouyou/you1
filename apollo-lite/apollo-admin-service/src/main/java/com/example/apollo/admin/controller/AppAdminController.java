package com.example.apollo.admin.controller;

import com.example.apollo.common.entity.AppInfo;
import com.example.apollo.common.entity.ClusterInfo;
import com.example.apollo.common.repository.AppInfoRepository;
import com.example.apollo.common.repository.ClusterInfoRepository;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/app")
@RequiredArgsConstructor
public class AppAdminController {

    private final AppInfoRepository appRepo;
    private final ClusterInfoRepository clusterRepo;

    @PostMapping
    public ResponseEntity<AppInfo> createApp(@RequestBody CreateApp request) {
        AppInfo app = AppInfo.builder()
                .appId(request.getAppId())
                .name(request.getName())
                .build();
        return ResponseEntity.ok(appRepo.save(app));
    }

    @PostMapping("/{appId}/clusters")
    public ResponseEntity<ClusterInfo> createCluster(@PathVariable String appId, @RequestBody CreateCluster request) {
        ClusterInfo cluster = ClusterInfo.builder()
                .appId(appId)
                .clusterName(request.getClusterName())
                .build();
        return ResponseEntity.ok(clusterRepo.save(cluster));
    }

    @GetMapping("/{appId}/clusters")
    public ResponseEntity<List<ClusterInfo>> listClusters(@PathVariable String appId) {
        return ResponseEntity.ok(clusterRepo.findByAppId(appId));
    }

    @Data
    public static class CreateApp {
        @NotBlank
        private String appId;
        @NotBlank
        private String name;
    }

    @Data
    public static class CreateCluster {
        @NotBlank
        private String clusterName;
    }
}
