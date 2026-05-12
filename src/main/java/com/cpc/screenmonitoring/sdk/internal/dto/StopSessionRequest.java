package com.cpc.screenmonitoring.sdk.internal.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class StopSessionRequest {
    @NotBlank
    private String deviceUuid;
}
