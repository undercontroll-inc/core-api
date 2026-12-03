package com.undercontroll.application.port.in.stockimport;

import com.undercontroll.application.dto.stockimport.RequestStockImportUploadCommand;
import com.undercontroll.application.dto.storage.UploadTicket;

public interface RequestStockImportUploadUseCase {

    UploadTicket execute(RequestStockImportUploadCommand input);

}
