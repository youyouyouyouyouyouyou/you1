package com.example.apollo.common.repository;

import com.example.apollo.common.entity.Item;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ItemRepository extends JpaRepository<Item, Long> {
    List<Item> findByNamespaceId(Long namespaceId);
}
