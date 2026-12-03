package com.undercontroll.application.port.in.insights;

import com.undercontroll.application.dto.insights.EnqueueInsightJobResult;

public interface EnqueueInsightJobUseCase {

    EnqueueInsightJobResult execute(boolean requeueFailed);

}
