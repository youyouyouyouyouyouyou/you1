package com.example.apollo.common.repository;

import com.example.apollo.common.entity.ReleaseHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReleaseHistoryRepository extends JpaRepository<ReleaseHistory, Long> {
    List<ReleaseHistory> findByNamespaceIdOrderByIdDesc(Long namespaceId);
}
