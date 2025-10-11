package com.example.apollo.common.repository;

import com.example.apollo.common.entity.AppInfo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AppInfoRepository extends JpaRepository<AppInfo, Long> {
    Optional<AppInfo> findByAppId(String appId);
}
