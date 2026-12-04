package com.undercontroll.infrastructure.logging;

import io.micrometer.common.KeyValues;
import org.springframework.http.server.observation.DefaultServerRequestObservationConvention;
import org.springframework.http.server.observation.ServerRequestObservationContext;
import org.springframework.stereotype.Component;

@Component
public class HttpServerObservationConvention extends DefaultServerRequestObservationConvention {
    @Override
    public KeyValues getHighCardinalityKeyValues(ServerRequestObservationContext context) {
        // The default http.url attribute includes public tracking tokens. The route template is already recorded.
        return KeyValues.empty();
    }
}
