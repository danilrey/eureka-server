package com.author.eurekaserver.config;

import org.junit.jupiter.api.Test;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.core.Ordered;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RestWebConfigurationTest {
    private static final String EUREKA_URL_PATTERN = "/eureka/*";

    private final RestWebConfiguration configuration = new RestWebConfiguration();

    @Test
    void registersTransactionFilterForEurekaPatternWithHighestPrecedence() {
        FilterRegistrationBean<RestTransactionFilter> registration =
                configuration.restTransactionFilterRegistration();

        assertInstanceOf(RestTransactionFilter.class, registration.getFilter());
        assertTrue(registration.getUrlPatterns().contains(EUREKA_URL_PATTERN));
        assertEquals(Ordered.HIGHEST_PRECEDENCE, registration.getOrder());
    }
}
