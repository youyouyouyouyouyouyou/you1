package com.example.apollo.common.repository;

import com.example.apollo.common.entity.ClusterInfo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ClusterInfoRepository extends JpaRepository<ClusterInfo, Long> {
    List<ClusterInfo> findByAppId(String appId);
    Optional<ClusterInfo> findByAppIdAndClusterName(String appId, String clusterName);
}
