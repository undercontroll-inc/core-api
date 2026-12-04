package com.undercontroll.application.port.in.order;

import com.undercontroll.application.dto.order.ReadApplianceLabelResult;
import java.util.UUID;

public interface ReadApplianceLabelUseCase {

    ReadApplianceLabelResult execute(UUID uploadId);
}
