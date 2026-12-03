package com.undercontroll.infrastructure.metrics;

import com.undercontroll.application.port.out.MetricName;
import com.undercontroll.application.port.out.MetricsGateway;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import java.util.EnumMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class MicrometerMetricsAdapter implements MetricsGateway {

    private final Map<MetricName, Counter> counters = new EnumMap<>(MetricName.class);
    private final Timer orderProcessingTimer;

    public MicrometerMetricsAdapter(MeterRegistry meterRegistry) {
        for (MetricName metric : MetricName.values()) {
            counters.put(metric, counter(meterRegistry, MeterSpec.of(metric)));
        }
        this.orderProcessingTimer = Timer.builder("order.processing.time")
                .description("Tempo de processamento de criação de pedidos")
                .register(meterRegistry);
        log.info("MicrometerMetricsAdapter initialized with all business metrics counters");
    }

    @Override
    public void increment(MetricName metric) {
        counters.get(metric).increment();
        log.debug("Metric {} incremented", metric);
    }

    @Override
    public void recordOrderProcessingTime(long startTimeMillis) {
        long duration = System.currentTimeMillis() - startTimeMillis;
        orderProcessingTimer.record(duration, TimeUnit.MILLISECONDS);
        log.debug("Order processing time recorded: {}ms", duration);
    }

    private static Counter counter(MeterRegistry registry, MeterSpec spec) {
        Counter.Builder builder = Counter.builder(spec.name()).description(spec.description());
        if (spec.type() != null) {
            builder.tag("type", spec.type());
        }
        return builder.register(registry);
    }

}
