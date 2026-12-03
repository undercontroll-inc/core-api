package com.undercontroll.infrastructure.logging;

import org.springframework.core.task.support.ContextPropagatingTaskDecorator;
import org.slf4j.MDC;
import org.springframework.core.task.TaskDecorator;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class MdcTaskDecorator implements TaskDecorator {

    private final TaskDecorator tracing = new ContextPropagatingTaskDecorator();

    @Override
    public Runnable decorate(Runnable runnable) {
        Runnable traced = tracing.decorate(runnable);
        Map<String, String> context = MDC.getCopyOfContextMap();
        return () -> {
            Map<String, String> previous = MDC.getCopyOfContextMap();
            if (context == null) {
                MDC.clear();
            } else {
                MDC.setContextMap(context);
            }
            try {
                traced.run();
            } finally {
                if (previous == null) {
                    MDC.clear();
                } else {
                    MDC.setContextMap(previous);
                }
            }
        };
    }
}
