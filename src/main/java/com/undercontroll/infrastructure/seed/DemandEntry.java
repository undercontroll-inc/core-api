package com.undercontroll.infrastructure.seed;

import com.undercontroll.domain.model.ComponentPart;

record DemandEntry(ComponentPart component, Long quantity) {}
