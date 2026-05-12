package com.cpc.screenmonitoring.sdk.internal;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.integration.mqtt.support.MqttHeaders;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.support.MessageBuilder;

import java.util.Map;

/**
 * Publishes screen commands to devices via the host application's MQTT output channel.
 * Requires the host to expose a {@code MessageChannel} bean named {@code mqttOutputChannel}.
 */
@Slf4j
public class ScreenCommandPublisher {

    private static final String SCREEN_CMD_TOPIC = "device/%s/screenCmd";
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final MessageChannel mqttOutputChannel;

    public ScreenCommandPublisher(@Qualifier("mqttOutputChannel") MessageChannel mqttOutputChannel) {
        this.mqttOutputChannel = mqttOutputChannel;
    }

    void sendStart(String deviceUuid, String quality) {
        publish(deviceUuid, Map.of("action", "start_screen", "quality", quality, "ts", System.currentTimeMillis()));
    }

    void sendStop(String deviceUuid) {
        publish(deviceUuid, Map.of("action", "stop_screen", "ts", System.currentTimeMillis()));
    }

    void sendQuality(String deviceUuid, String quality) {
        publish(deviceUuid, Map.of("action", "set_quality", "quality", quality, "ts", System.currentTimeMillis()));
    }

    private void publish(String deviceUuid, Map<String, Object> payload) {
        String topic = String.format(SCREEN_CMD_TOPIC, deviceUuid);
        try {
            String json = MAPPER.writeValueAsString(payload);
            boolean sent = mqttOutputChannel.send(
                    MessageBuilder.withPayload(json)
                            .setHeader(MqttHeaders.TOPIC, topic)
                            .setHeader(MqttHeaders.QOS, 1)
                            .build()
            );
            if (!sent) log.warn("Failed to publish screen command to {}", topic);
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize screen command for device {}", deviceUuid, e);
        }
    }
}
