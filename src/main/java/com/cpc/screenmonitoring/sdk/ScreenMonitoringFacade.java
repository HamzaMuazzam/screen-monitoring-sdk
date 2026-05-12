package com.cpc.screenmonitoring.sdk;

/**
 * The only SDK type the host application needs to import.
 * Inject this bean in MQQTListener to route device ACKs into the SDK.
 */
public interface ScreenMonitoringFacade {

    /**
     * Call this from the host's MQTT listener when a screenAck message arrives.
     *
     * @param deviceUuid UUID of the reporting device
     * @param payload    raw JSON payload from the device, e.g. {"status":"stopped"}
     */
    void handleAck(String deviceUuid, String payload);
}
