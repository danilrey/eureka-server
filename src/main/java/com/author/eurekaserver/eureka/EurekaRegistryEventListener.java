package com.author.eurekaserver.eureka;

import com.netflix.appinfo.InstanceInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.event.Level;
import org.springframework.cloud.netflix.eureka.server.event.EurekaInstanceCanceledEvent;
import org.springframework.cloud.netflix.eureka.server.event.EurekaInstanceRegisteredEvent;
import org.springframework.cloud.netflix.eureka.server.event.EurekaInstanceRenewedEvent;
import org.springframework.cloud.netflix.eureka.server.event.EurekaRegistryAvailableEvent;
import org.springframework.cloud.netflix.eureka.server.event.EurekaServerStartedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class EurekaRegistryEventListener {
    private static final Logger LOG = LoggerFactory.getLogger(EurekaRegistryEventListener.class);
    private static final String UNKNOWN_VALUE = "unknown";
    private static final String EVENT_REGISTERED = "REGISTERED";
    private static final String EVENT_CANCELED = "CANCELED";
    private static final String EVENT_RENEWED = "RENEWED";
    private static final String EVENT_REGISTRY_AVAILABLE = "REGISTRY_AVAILABLE";
    private static final String EVENT_SERVER_STARTED = "SERVER_STARTED";

    @EventListener
    public void onInstanceRegistered(EurekaInstanceRegisteredEvent event) {
        InstanceInfo info = event.getInstanceInfo();
        String appName = info == null ? UNKNOWN_VALUE : safeValue(info.getAppName());
        String instanceId = info == null ? UNKNOWN_VALUE : safeValue(info.getInstanceId());

        logInstanceEvent(Level.INFO, EVENT_REGISTERED, appName, instanceId, event.isReplication());
    }

    @EventListener
    public void onInstanceCanceled(EurekaInstanceCanceledEvent event) {
        logInstanceEvent(
                Level.INFO,
                EVENT_CANCELED,
                safeValue(event.getAppName()),
                safeValue(event.getServerId()),
                event.isReplication()
        );
    }

    @EventListener
    public void onInstanceRenewed(EurekaInstanceRenewedEvent event) {
        logInstanceEvent(
                Level.DEBUG,
                EVENT_RENEWED,
                safeValue(event.getAppName()),
                safeValue(event.getServerId()),
                event.isReplication()
        );
    }

    @EventListener(EurekaRegistryAvailableEvent.class)
    public void onRegistryAvailable() {
        logLifecycleEvent(EVENT_REGISTRY_AVAILABLE);
    }

    @EventListener(EurekaServerStartedEvent.class)
    public void onServerStarted() {
        logLifecycleEvent(EVENT_SERVER_STARTED);
    }

    private static void logInstanceEvent(Level level,
                                         String eventName,
                                         String appName,
                                         String instanceId,
                                         boolean replication) {
        LOG.atLevel(level).log("Eureka instance event={} service={} instanceId={} replication={}",
                eventName, appName, instanceId, replication);
    }

    private static void logLifecycleEvent(String eventName) {
        LOG.info("Eureka server lifecycle event={}", eventName);
    }

    private static String safeValue(String value) {
        return value == null || value.isBlank() ? UNKNOWN_VALUE : value;
    }
}
