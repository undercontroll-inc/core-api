package com.undercontroll.application.port.out;

import com.undercontroll.domain.model.stockimport.InvoiceExtraction;
import com.undercontroll.domain.model.stockimport.InvoiceFile;

public interface InvoiceExtractionGateway {

    InvoiceExtraction extract(InvoiceFile file);
}
