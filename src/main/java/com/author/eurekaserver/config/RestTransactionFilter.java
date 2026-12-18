package com.author.eurekaserver.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

public class RestTransactionFilter extends OncePerRequestFilter {
    public static final String TRANSACTION_ID = "transactionId";
    public static final String TRANSACTION_HEADER = "X-Transaction-Id";

    private static final Logger LOG = LoggerFactory.getLogger(RestTransactionFilter.class);
    private static final String EUREKA_PREFIX = "/eureka/";
    private static final List<String> STATIC_EUREKA_PREFIXES = List.of(
            "/eureka/css/",
            "/eureka/js/",
            "/eureka/images/",
            "/eureka/fonts/"
    );
    private static final String EMPTY_QUERY = "";
    private static final String LOG_TRANSACTION_STARTED = "REST transaction started";
    private static final String LOG_REQUEST = "REST request method={} path={} contentType={} contentLength={} query={}";
    private static final String LOG_RESPONSE = "REST response method={} path={} status={} message={}";

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = stripContextPath(request);

        if (isStaticEurekaAsset(path)) {
            return true;
        }

        return !path.startsWith(EUREKA_PREFIX);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String transactionId = resolveTransactionId(request);
        response.setHeader(TRANSACTION_HEADER, transactionId);

        try (MDC.MDCCloseable ignored = MDC.putCloseable(TRANSACTION_ID, transactionId)) {
            LOG.info(LOG_TRANSACTION_STARTED);
            LOG.info(LOG_REQUEST,
                    request.getMethod(),
                    request.getRequestURI(),
                    request.getContentType(),
                    request.getContentLengthLong(),
                    resolveQuery(request));

            try {
                chain.doFilter(request, response);
            } catch (ServletException | IOException | RuntimeException exception) {
                logResponse(request, HttpStatus.INTERNAL_SERVER_ERROR.value());

                throw exception;
            }

            logResponse(request, response.getStatus());
        }
    }

    private String resolveTransactionId(HttpServletRequest request) {
        String incoming = request.getHeader(TRANSACTION_HEADER);

        if (incoming != null && !incoming.isBlank()) {
            return incoming.trim();
        }

        return UUID.randomUUID().toString();
    }

    private String resolveQuery(HttpServletRequest request) {
        String query = request.getQueryString();

        return query == null ? EMPTY_QUERY : query;
    }

    private String stripContextPath(HttpServletRequest request) {
        String uri = request.getRequestURI();
        String contextPath = request.getContextPath();

        if (contextPath != null && !contextPath.isEmpty() && uri.startsWith(contextPath)) {
            return uri.substring(contextPath.length());
        }

        return uri;
    }

    private boolean isStaticEurekaAsset(String path) {
        return STATIC_EUREKA_PREFIXES.stream().anyMatch(path::startsWith);
    }

    private void logResponse(HttpServletRequest request, int statusCode) {
        HttpStatus status = HttpStatus.resolve(statusCode);
        String message = status == null ? EMPTY_QUERY : status.getReasonPhrase();

        LOG.info(LOG_RESPONSE, request.getMethod(), request.getRequestURI(), statusCode, message);
    }
}
