package com.example.apollo.common.repository;

import com.example.apollo.common.entity.NamespaceInfo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface NamespaceInfoRepository extends JpaRepository<NamespaceInfo, Long> {
    Optional<NamespaceInfo> findByAppIdAndClusterNameAndNamespaceName(String appId, String clusterName, String namespaceName);
}
