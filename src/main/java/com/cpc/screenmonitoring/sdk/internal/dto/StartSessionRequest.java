package com.cpc.screenmonitoring.sdk.internal.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class StartSessionRequest {

    @NotBlank
    private String deviceUuid;
    @NotBlank
    private String quality;
}
