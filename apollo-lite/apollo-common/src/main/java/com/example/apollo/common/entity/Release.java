package com.example.apollo.common.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;

@Entity
@Table(name = "release_info", indexes = {
        @Index(name = "idx_rel_ns", columnList = "namespaceId"),
        @Index(name = "idx_rel_key", columnList = "releaseKey", unique = true)
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Release {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long namespaceId;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String configurations; // JSON snapshot

    @Column(nullable = false, length = 100)
    private String releaseKey;

    @Column(nullable = false)
    private boolean isAbandoned;

    @Column(nullable = false)
    private OffsetDateTime createdAt;

    @PrePersist
    public void prePersist() {
        if (createdAt == null) {
            createdAt = OffsetDateTime.now();
        }
    }
}
