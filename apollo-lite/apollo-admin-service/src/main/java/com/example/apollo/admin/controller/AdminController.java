package com.example.apollo.admin.controller;

import com.example.apollo.admin.service.ReleaseService;
import com.example.apollo.common.entity.Release;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.constraints.NotBlank;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final ReleaseService releaseService;

    @PostMapping("/publish")
    public ResponseEntity<Release> publish(@RequestBody @Validated PublishRequest request) {
        Release release = releaseService.publish(request.getAppId(), request.getClusterName(), request.getNamespaceName());
        return ResponseEntity.ok(release);
    }

    @Data
    public static class PublishRequest {
        @NotBlank
        private String appId;
        @NotBlank
        private String clusterName;
        @NotBlank
        private String namespaceName;
    }
}
