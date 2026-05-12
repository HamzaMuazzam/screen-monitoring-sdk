package com.cpc.screenmonitoring.sdk.internal;

import com.cpc.screenmonitoring.sdk.ScreenMonitoringFacade;
import com.cpc.screenmonitoring.sdk.internal.dto.ScreenSessionResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Map;

@Slf4j
@Transactional(readOnly = true)
public class ScreenMonitoringServiceImpl implements ScreenMonitoringFacade {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final ScreenSessionJpaRepository repository;
    private final ScreenCommandPublisher publisher;

    public ScreenMonitoringServiceImpl(ScreenSessionJpaRepository repository,
                                       ScreenCommandPublisher publisher) {
        this.repository = repository;
        this.publisher = publisher;
    }

    @Transactional
    public ScreenSessionResponse startScreen(String deviceUuid, String quality) {
        String callerEmail = resolveCallerEmail();

        if (repository.existsByDeviceUuidAndStatus(deviceUuid, SessionStatus.ACTIVE)) {
            stopActiveSession(deviceUuid);
        }

        ScreenSessionEntity session = ScreenSessionEntity.builder()
                .deviceUuid(deviceUuid)
                .status(SessionStatus.ACTIVE)
                .qualityLevel(quality)
                .startedByEmail(callerEmail)
                .build();
        session = repository.save(session);

        publisher.sendStart(deviceUuid, quality);
        log.info("Screen session started: id={}, device={}, quality={}", session.getId(), deviceUuid, quality);
        return ScreenSessionResponse.from(session);
    }

    @Transactional
    public ScreenSessionResponse stopScreen(String deviceUuid) {
        ScreenSessionEntity session = repository
                .findTopByDeviceUuidAndStatusOrderByStartedAtDesc(deviceUuid, SessionStatus.ACTIVE)
                .orElseThrow(() -> new IllegalStateException("No active screen session for device: " + deviceUuid));

        publisher.sendStop(deviceUuid);
        finishSession(session, SessionStatus.STOPPED);

        log.info("Screen session stopped: id={}, device={}, duration={}s",
                session.getId(), deviceUuid, session.getDurationSeconds());
        return ScreenSessionResponse.from(session);
    }

    @Transactional
    public ScreenSessionResponse setQuality(String deviceUuid, String quality) {
        ScreenSessionEntity session = repository
                .findTopByDeviceUuidAndStatusOrderByStartedAtDesc(deviceUuid, SessionStatus.ACTIVE)
                .orElseThrow(() -> new IllegalStateException("No active screen session for device: " + deviceUuid));

        session.setQualityLevel(quality);
        repository.save(session);
        publisher.sendQuality(deviceUuid, quality);

        log.info("Quality changed to {} for device {}", quality, deviceUuid);
        return ScreenSessionResponse.from(session);
    }

    public boolean isActive(String deviceUuid) {
        return repository.existsByDeviceUuidAndStatus(deviceUuid, SessionStatus.ACTIVE);
    }

    public Page<ScreenSessionResponse> getSessions(String deviceUuid, Pageable pageable) {
        return repository.findAllByDeviceUuidOrderByStartedAtDesc(deviceUuid, pageable)
                .map(ScreenSessionResponse::from);
    }

    @Override
    @Transactional
    public void handleAck(String deviceUuid, String payload) {
        try {
            Map<?, ?> map = MAPPER.readValue(payload, Map.class);
            String status = String.valueOf(map.getOrDefault("status", null));
            switch (status.toLowerCase()) {
                case "error" -> repository
                        .findTopByDeviceUuidAndStatusOrderByStartedAtDesc(deviceUuid, SessionStatus.ACTIVE)
                        .ifPresent(s -> finishSession(s, SessionStatus.ERROR));
                case "stopped" -> repository
                        .findTopByDeviceUuidAndStatusOrderByStartedAtDesc(deviceUuid, SessionStatus.ACTIVE)
                        .ifPresent(s -> finishSession(s, SessionStatus.STOPPED));
                default -> log.debug("Unhandled screenAck status '{}' from device {}", status, deviceUuid);
            }
        } catch (Exception e) {
            log.error("Failed to process screenAck from device={}: {}", deviceUuid, e.getMessage());
        }
    }

    // ── helpers ────────────────────────────────────────────────────────────────

    private void finishSession(ScreenSessionEntity s, SessionStatus status) {
        s.setStatus(status);
        s.setStoppedAt(LocalDateTime.now());
        if (s.getStartedAt() != null) {
            s.setDurationSeconds(ChronoUnit.SECONDS.between(s.getStartedAt(), s.getStoppedAt()));
        }
        repository.save(s);
    }

    private void stopActiveSession(String deviceUuid) {
        repository.findTopByDeviceUuidAndStatusOrderByStartedAtDesc(deviceUuid, SessionStatus.ACTIVE)
                .ifPresent(s -> finishSession(s, SessionStatus.STOPPED));
    }

    private String resolveCallerEmail() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        return (auth != null && auth.isAuthenticated()) ? auth.getName() : "system";
    }
}
