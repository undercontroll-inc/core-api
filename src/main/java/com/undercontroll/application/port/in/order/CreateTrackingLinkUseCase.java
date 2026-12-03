package com.undercontroll.application.port.in.order;



public interface CreateTrackingLinkUseCase {

    Output execute(Integer orderId);

    record Output(String trackingUrl, String whatsappText) {
    }
}
