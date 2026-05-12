package com.cpc.screenmonitoring.sdk.internal;

import com.cpc.screenmonitoring.sdk.internal.dto.ScreenSessionResponse;
import com.cpc.screenmonitoring.sdk.internal.dto.StartSessionRequest;
import com.cpc.screenmonitoring.sdk.internal.dto.StopSessionRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * REST endpoints for screen monitoring.
 * Paths match the frontend's screen.service.ts expectations:
 *   POST   /v1/screen-monitoring/start
 *   POST   /v1/screen-monitoring/stop
 *   PATCH  /v1/screen-monitoring/quality/{deviceUuid}?quality=HIGH
 *   GET    /v1/screen-monitoring/status/{deviceUuid}
 *   GET    /v1/screen-monitoring/sessions/device/{deviceUuid}?page=0&size=20
 */
@RestController
@RequestMapping("/v1/screen-monitoring")
@RequiredArgsConstructor
public class ScreenSessionController {

    private final ScreenMonitoringServiceImpl service;

    @PostMapping("/start")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Map<String, Object>> start(@Valid @RequestBody StartSessionRequest req) {
        ScreenSessionResponse session = service.startScreen(req.getDeviceUuid(), req.getQuality());
        return ok("Screen session started", session);
    }

    @PostMapping("/stop")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Map<String, Object>> stop(@Valid @RequestBody StopSessionRequest req) {
        ScreenSessionResponse session = service.stopScreen(req.getDeviceUuid());
        return ok("Screen session stopped", session);
    }

    @PatchMapping("/quality/{deviceUuid}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Map<String, Object>> setQuality(
            @PathVariable String deviceUuid,
            @RequestParam String quality) {
        ScreenSessionResponse session = service.setQuality(deviceUuid, quality);
        return ok("Quality updated", session);
    }

    @GetMapping("/status/{deviceUuid}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Map<String, Object>> status(@PathVariable String deviceUuid) {
        return ok("Status retrieved", service.isActive(deviceUuid));
    }

    @GetMapping("/sessions/device/{deviceUuid}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Map<String, Object>> sessions(
            @PathVariable("deviceUuid") String deviceUuid,
            @RequestParam(name = "page",  defaultValue = "0")  int page,
            @RequestParam(name = "size",  defaultValue = "20") int size) {
        Page<ScreenSessionResponse> result = service.getSessions(
                deviceUuid, PageRequest.of(page, size, Sort.by("startedAt").descending()));
        return ok("Sessions retrieved", result);
    }

    private ResponseEntity<Map<String, Object>> ok(String message, Object data) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("success", true);
        body.put("message", message);
        body.put("data", data);
        body.put("timestamp", LocalDateTime.now().toString());
        return ResponseEntity.ok(body);
    }
}
