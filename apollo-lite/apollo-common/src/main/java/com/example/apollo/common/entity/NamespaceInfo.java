package com.example.apollo.common.entity;

import com.example.apollo.common.enums.ConfigFormat;
import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;

@Entity
@Table(name = "namespace_info", indexes = {
        @Index(name = "idx_ns_app_cluster_ns", columnList = "appId,clusterName,namespaceName", unique = true)
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NamespaceInfo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String appId;

    @Column(nullable = false, length = 100)
    private String clusterName;

    @Column(nullable = false, length = 200)
    private String namespaceName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ConfigFormat format;

    @Column(nullable = false)
    private boolean isPublic;

    @Column(nullable = false)
    private OffsetDateTime createdAt;

    @PrePersist
    public void prePersist() {
        if (createdAt == null) {
            createdAt = OffsetDateTime.now();
        }
    }
}
