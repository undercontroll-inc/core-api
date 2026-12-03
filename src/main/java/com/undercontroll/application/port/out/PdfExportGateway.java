package com.undercontroll.application.port.out;

import com.undercontroll.application.dto.order.ServiceOrderDocument;

public interface PdfExportGateway {

    byte[] exportOS(ServiceOrderDocument document);

}
