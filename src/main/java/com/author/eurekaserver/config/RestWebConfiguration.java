package com.author.eurekaserver.config;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;

@Configuration(proxyBeanMethods = false)
public class RestWebConfiguration {
    private static final String EUREKA_URL_PATTERN = "/eureka/*";

    @Bean
    public FilterRegistrationBean<RestTransactionFilter> restTransactionFilterRegistration() {
        FilterRegistrationBean<RestTransactionFilter> registration =
                new FilterRegistrationBean<>(new RestTransactionFilter());
        registration.addUrlPatterns(EUREKA_URL_PATTERN);
        registration.setOrder(Ordered.HIGHEST_PRECEDENCE);

        return registration;
    }
}
