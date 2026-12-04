package com.undercontroll.infrastructure.logging;

import com.undercontroll.domain.model.time.ElapsedTime;
import jakarta.servlet.AsyncEvent;
import jakarta.servlet.AsyncListener;
import jakarta.servlet.FilterChain;
import org.springframework.web.servlet.HandlerMapping;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;
import java.util.regex.Pattern;

@Slf4j
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 2)
public class RequestMdcFilter extends OncePerRequestFilter {

    private static final Pattern SAFE_ID = Pattern.compile("[A-Za-z0-9._-]{1,128}");
    public static final String REQUEST_ID_HEADER = "X-Request-Id";
    public static final String CORRELATION_ID_HEADER = "X-Correlation-Id";

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        long started = System.nanoTime();
        String correlationId = firstHeader(request, REQUEST_ID_HEADER, CORRELATION_ID_HEADER);
        if (!StringUtils.hasText(correlationId)) {
            correlationId = UUID.randomUUID().toString();
        }
        var previous = MDC.getCopyOfContextMap();
        MDC.put(MdcKeys.CORRELATION_ID, correlationId);
        MDC.put(MdcKeys.REQUEST_ID, correlationId);
        response.setHeader(REQUEST_ID_HEADER, correlationId);
        boolean failed = false;
        try {
            filterChain.doFilter(request, response);
        } catch (IOException | ServletException | RuntimeException ex) {
            failed = true;
            throw ex;
        } finally {
            try {
                if (shouldLog(request.getRequestURI())) {
                    if (request.isAsyncStarted()) {
                        registerCompletion(request, response, started);
                    } else {
                        completed(request, failed ? 500 : response.getStatus(), started);
                    }
                }
            } finally {
                restore(previous);
            }
        }
    }

    private static void registerCompletion(HttpServletRequest request, HttpServletResponse response, long started) {
        var context = MDC.getCopyOfContextMap();
        var logged = new AtomicBoolean();
        Runnable finish = () -> {
            if (!logged.compareAndSet(false, true)) return;
            var previous = MDC.getCopyOfContextMap();
            try {
                restore(context);
                completed(request, response.getStatus(), started);
            } finally {
                restore(previous);
            }
        };
        try {
            request.getAsyncContext().addListener(new AsyncListener() {
                public void onComplete(AsyncEvent event) { finish.run(); }
                public void onTimeout(AsyncEvent event) {}
                public void onError(AsyncEvent event) {}
                public void onStartAsync(AsyncEvent event) { event.getAsyncContext().addListener(this); }
            });
        } catch (IllegalStateException alreadyCompleted) {
            finish.run();
        }
    }

    private static void completed(HttpServletRequest request, int status, long started) {
        log.atInfo().addKeyValue("event", "http.completed").addKeyValue("method", request.getMethod())
                .addKeyValue("route", routePattern(request)).addKeyValue("status", status)
                .addKeyValue("durationMs", ElapsedTime.millisSince(started)).log("HTTP request completed");
    }

    public static String routePattern(HttpServletRequest request) {
        Object pattern = request.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE);
        return pattern == null ? "unmatched" : pattern.toString();
    }

    private static void restore(Map<String, String> context) {
        if (context == null) MDC.clear();
        else MDC.setContextMap(context);
    }

    static boolean shouldLog(String path) {
        if (path == null || path.isBlank()) {
            return false;
        }
        return !path.startsWith("/actuator")
                && !path.startsWith("/swagger-ui")
                && !path.startsWith("/v3/api-docs")
                && !path.startsWith("/h2-console");
    }

    private static String firstHeader(HttpServletRequest request, String... names) {
        for (String name : names) {
            String value = request.getHeader(name);
            if (value != null && SAFE_ID.matcher(value).matches()) {
                return value.trim();
            }
        }
        return null;
    }
}
