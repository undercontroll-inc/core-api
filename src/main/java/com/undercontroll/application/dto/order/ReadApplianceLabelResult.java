package com.undercontroll.application.dto.order;

import com.undercontroll.domain.model.LabelReading;

public record ReadApplianceLabelResult(boolean isLabel, String type, String brand, String model, String serial,
        String voltage, double confidence) {
    public static ReadApplianceLabelResult from(LabelReading value) {
        return new ReadApplianceLabelResult(value.isLabel(), value.type(), value.brand(), value.model(),
                value.serial(), value.voltage(), value.confidence());
    }
}
