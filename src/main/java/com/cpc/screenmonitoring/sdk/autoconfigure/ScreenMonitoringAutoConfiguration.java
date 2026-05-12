package com.cpc.screenmonitoring.sdk.autoconfigure;

import com.cpc.screenmonitoring.sdk.internal.*;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigurationPackage;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.messaging.MessageChannel;

/**
 * Auto-configures the screen monitoring SDK inside any Spring Boot host application.
 *
 * What this wires up automatically:
 * - JPA entity + repository in the host's EntityManager (via @AutoConfigurationPackage)
 * - ScreenMonitoringServiceImpl  — business logic + ScreenMonitoringFacade
 * - ScreenCommandPublisher       — publishes MQTT commands via host's mqttOutputChannel
 * - ScreenSessionController      — REST endpoints at /v1/screen-monitoring/**
 *
 * The host application must expose:
 * - A {@code DataSource} (auto-provided by Spring Boot)
 * - A {@code MessageChannel} bean named {@code mqttOutputChannel}
 *
 * The host application needs to add ONE wiring point in its MQQTListener:
 * <pre>
 *   @Autowired ScreenMonitoringFacade screenMonitoringFacade;
 *   // in routeMessage():
 *   if (topic.endsWith("/screenAck")) screenMonitoringFacade.handleAck(uuid, payload);
 * </pre>
 */
@AutoConfiguration
@AutoConfigurationPackage(basePackages = "com.cpc.screenmonitoring.sdk.internal")
public class ScreenMonitoringAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public ScreenCommandPublisher screenCommandPublisher(
            @Qualifier("mqttOutputChannel") MessageChannel mqttOutputChannel) {
        return new ScreenCommandPublisher(mqttOutputChannel);
    }

    @Bean
    @ConditionalOnMissingBean
    public ScreenMonitoringServiceImpl screenMonitoringService(
            ScreenSessionJpaRepository repository,
            ScreenCommandPublisher publisher) {
        return new ScreenMonitoringServiceImpl(repository, publisher);
    }

    @Bean
    @ConditionalOnMissingBean
    public ScreenSessionController screenSessionController(ScreenMonitoringServiceImpl service) {
        return new ScreenSessionController(service);
    }
}
