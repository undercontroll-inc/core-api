package com.undercontroll.application.port.out;

import com.undercontroll.domain.model.ServiceOrderDocument;

public interface PdfExportGateway {

    byte[] exportOS(ServiceOrderDocument document);

}
