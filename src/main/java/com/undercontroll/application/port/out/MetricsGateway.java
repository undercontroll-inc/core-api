package com.undercontroll.application.port.out;



public interface MetricsGateway {

    void increment(MetricName metric);

    void recordOrderProcessingTime(long startTimeMillis);
}
