package com.example.apollo.common.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;

@Entity
@Table(name = "release_history", indexes = {
        @Index(name = "idx_rel_hist_ns", columnList = "namespaceId")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReleaseHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long namespaceId;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String operation; // publish, rollback, gray, etc

    @Column(nullable = false)
    private Long releaseId;

    @Column(nullable = false)
    private OffsetDateTime createdAt;

    @PrePersist
    public void prePersist() {
        if (createdAt == null) {
            createdAt = OffsetDateTime.now();
        }
    }
}
