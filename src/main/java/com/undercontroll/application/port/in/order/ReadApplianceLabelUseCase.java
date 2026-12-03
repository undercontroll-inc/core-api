package com.undercontroll.application.port.in.order;

import com.undercontroll.domain.model.LabelReading;
import java.util.UUID;

public interface ReadApplianceLabelUseCase {

    LabelReading execute(UUID uploadId);
}
