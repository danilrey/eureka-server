package com.author.eurekaserver.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RestTransactionFilterTest {
    private static final String INCOMING_TRANSACTION_ID = "downstream-tx-42";
    private static final String PADDED_TRANSACTION_ID = "  " + INCOMING_TRANSACTION_ID + "  ";
    private static final String BLANK_TRANSACTION_ID = "   ";
    private static final String METHOD_GET = "GET";
    private static final String METHOD_POST = "POST";
    private static final String EUREKA_APPS_PATH = "/eureka/apps";
    private static final String EUREKA_CSS_PATH = "/eureka/css/wro.css";
    private static final String HEALTH_PATH = "/actuator/health";
    private static final String QUERY_STRING = "status=UP";
    private static final String CHAIN_FAILURE_MESSAGE = "Chain failure";

    private final RestTransactionFilter filter = new RestTransactionFilter();

    @Test
    void filtersEurekaApiPathsAndSkipsStaticAssetsAndActuator() {
        assertFalse(filter.shouldNotFilter(new MockHttpServletRequest(METHOD_GET, EUREKA_APPS_PATH)));
        assertTrue(filter.shouldNotFilter(new MockHttpServletRequest(METHOD_GET, EUREKA_CSS_PATH)));
        assertTrue(filter.shouldNotFilter(new MockHttpServletRequest(METHOD_GET, HEALTH_PATH)));
    }

    @Test
    void generatesTransactionIdSetsHeaderAndClearsMdc() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest(METHOD_GET, EUREKA_APPS_PATH);
        request.setQueryString(QUERY_STRING);
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicReference<String> mdcInsideChain = new AtomicReference<>();

        FilterChain chain = (req, res) -> mdcInsideChain.set(MDC.get(RestTransactionFilter.TRANSACTION_ID));

        filter.doFilter(request, response, chain);

        String headerId = response.getHeader(RestTransactionFilter.TRANSACTION_HEADER);
        assertNotNull(headerId);
        assertEquals(headerId, mdcInsideChain.get());
        assertNull(MDC.get(RestTransactionFilter.TRANSACTION_ID));
    }

    @Test
    void propagatesIncomingTransactionIdAndGeneratesWhenBlank() throws Exception {
        MockHttpServletRequest validRequest = new MockHttpServletRequest(METHOD_GET, EUREKA_APPS_PATH);
        validRequest.addHeader(RestTransactionFilter.TRANSACTION_HEADER, PADDED_TRANSACTION_ID);
        MockHttpServletResponse validResponse = new MockHttpServletResponse();

        filter.doFilter(validRequest, validResponse, (req, res) -> {
        });

        assertEquals(INCOMING_TRANSACTION_ID, validResponse.getHeader(RestTransactionFilter.TRANSACTION_HEADER));

        MockHttpServletRequest blankRequest = new MockHttpServletRequest(METHOD_GET, EUREKA_APPS_PATH);
        blankRequest.addHeader(RestTransactionFilter.TRANSACTION_HEADER, BLANK_TRANSACTION_ID);
        MockHttpServletResponse blankResponse = new MockHttpServletResponse();

        filter.doFilter(blankRequest, blankResponse, (req, res) -> {
        });

        String generatedId = blankResponse.getHeader(RestTransactionFilter.TRANSACTION_HEADER);
        assertNotNull(generatedId);
        assertFalse(generatedId.isBlank());
    }

    @Test
    void clearsMdcAndRethrowsExceptionFromChain() {
        MockHttpServletRequest request = new MockHttpServletRequest(METHOD_POST, EUREKA_APPS_PATH);
        MockHttpServletResponse response = new MockHttpServletResponse();

        FilterChain failingChain = (req, res) -> {
            throw new ServletException(CHAIN_FAILURE_MESSAGE);
        };

        assertThrows(ServletException.class, () -> filter.doFilter(request, response, failingChain));
        assertNull(MDC.get(RestTransactionFilter.TRANSACTION_ID));
    }
}
