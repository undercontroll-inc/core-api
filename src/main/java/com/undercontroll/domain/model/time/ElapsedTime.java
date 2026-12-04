package com.undercontroll.domain.model.time;

import java.util.concurrent.TimeUnit;

public final class ElapsedTime {

    private ElapsedTime() {
    }

    public static long millisSince(long startNanos) {
        return TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startNanos);
    }
}
