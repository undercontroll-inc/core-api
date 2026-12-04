package com.undercontroll.application.port.out;

import com.undercontroll.domain.model.stockimport.InvoiceExtraction;

public interface NfeXmlGateway {

    InvoiceExtraction parse(byte[] xml);
}
