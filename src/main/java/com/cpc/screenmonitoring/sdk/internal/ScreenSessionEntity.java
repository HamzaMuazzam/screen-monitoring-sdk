package com.cpc.screenmonitoring.sdk.internal;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "screen_sessions", indexes = {
        @Index(name = "idx_ss_device_uuid", columnList = "device_uuid"),
        @Index(name = "idx_ss_status",      columnList = "status"),
        @Index(name = "idx_ss_started_at",  columnList = "started_at")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScreenSessionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "device_uuid", nullable = false, length = 64)
    private String deviceUuid;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SessionStatus status;

    @Column(name = "quality_level", length = 20)
    private String qualityLevel;

    @Column(name = "started_by_email", length = 255)
    private String startedByEmail;

    @CreationTimestamp
    @Column(name = "started_at", nullable = false, updatable = false)
    private LocalDateTime startedAt;

    @Column(name = "stopped_at")
    private LocalDateTime stoppedAt;

    @Column(name = "duration_seconds")
    private Long durationSeconds;
}
