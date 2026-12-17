package com.author.eurekaserver.eureka;

import com.netflix.appinfo.InstanceInfo;
import org.junit.jupiter.api.Test;
import org.springframework.cloud.netflix.eureka.server.event.EurekaInstanceCanceledEvent;
import org.springframework.cloud.netflix.eureka.server.event.EurekaInstanceRegisteredEvent;
import org.springframework.cloud.netflix.eureka.server.event.EurekaInstanceRenewedEvent;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class EurekaRegistryEventListenerTest {
    private static final String SERVICE_NAME = "GYM-CRM";
    private static final String INSTANCE_ID = "localhost:gym-crm:8080";
    private static final int LEASE_DURATION = 90;

    private final EurekaRegistryEventListener listener = new EurekaRegistryEventListener();

    @Test
    void handlesInstanceAndLifecycleEventsWithoutError() {
        InstanceInfo info = mock(InstanceInfo.class);
        when(info.getAppName()).thenReturn(SERVICE_NAME);
        when(info.getInstanceId()).thenReturn(INSTANCE_ID);

        assertDoesNotThrow(() -> listener.onInstanceRegistered(
                new EurekaInstanceRegisteredEvent(this, info, LEASE_DURATION, false)));
        assertDoesNotThrow(() -> listener.onInstanceCanceled(
                new EurekaInstanceCanceledEvent(this, SERVICE_NAME, INSTANCE_ID, true)));
        assertDoesNotThrow(() -> listener.onInstanceRenewed(
                new EurekaInstanceRenewedEvent(this, SERVICE_NAME, INSTANCE_ID, info, false)));
        assertDoesNotThrow(listener::onRegistryAvailable);
        assertDoesNotThrow(listener::onServerStarted);
    }

    @Test
    void handlesNullInstanceInfoSafely() {
        assertDoesNotThrow(() -> listener.onInstanceRegistered(
                new EurekaInstanceRegisteredEvent(this, null, LEASE_DURATION, false)));
    }
}
