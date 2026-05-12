package com.cpc.screenmonitoring.sdk.internal.dto;

import com.cpc.screenmonitoring.sdk.internal.ScreenSessionEntity;
import com.cpc.screenmonitoring.sdk.internal.SessionStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class ScreenSessionResponse {
    private Long id;
    private String deviceUuid;
    private SessionStatus status;
    private String qualityLevel;
    private String startedByEmail;
    private LocalDateTime startedAt;
    private LocalDateTime stoppedAt;
    private Long durationSeconds;

    public static ScreenSessionResponse from(ScreenSessionEntity e) {
        return ScreenSessionResponse.builder()
                .id(e.getId())
                .deviceUuid(e.getDeviceUuid())
                .status(e.getStatus())
                .qualityLevel(e.getQualityLevel())
                .startedByEmail(e.getStartedByEmail())
                .startedAt(e.getStartedAt())
                .stoppedAt(e.getStoppedAt())
                .durationSeconds(e.getDurationSeconds())
                .build();
    }
}
