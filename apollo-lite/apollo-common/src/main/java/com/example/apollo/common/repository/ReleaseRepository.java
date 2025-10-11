package com.example.apollo.common.repository;

import com.example.apollo.common.entity.Release;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ReleaseRepository extends JpaRepository<Release, Long> {
    List<Release> findByNamespaceIdOrderByIdDesc(Long namespaceId);
    Optional<Release> findTopByNamespaceIdOrderByIdDesc(Long namespaceId);
    Optional<Release> findByReleaseKey(String releaseKey);
}
