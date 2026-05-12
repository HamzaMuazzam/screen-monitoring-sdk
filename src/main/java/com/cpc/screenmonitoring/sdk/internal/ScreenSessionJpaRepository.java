package com.cpc.screenmonitoring.sdk.internal;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Repository
public interface ScreenSessionJpaRepository extends JpaRepository<ScreenSessionEntity, Long> {

    boolean existsByDeviceUuidAndStatus(String deviceUuid, SessionStatus status);

    Optional<ScreenSessionEntity> findTopByDeviceUuidAndStatusOrderByStartedAtDesc(
            String deviceUuid, SessionStatus status);

    Page<ScreenSessionEntity> findAllByDeviceUuidOrderByStartedAtDesc(
            String deviceUuid, Pageable pageable);
}
