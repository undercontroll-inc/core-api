package com.undercontroll.application.usecase.stockimport;

import com.undercontroll.application.dto.stockimport.RequestStockImportUploadCommand;
import com.undercontroll.application.exception.StockImportUnavailableException;
import com.undercontroll.application.port.in.stockimport.RequestStockImportUploadUseCase;
import com.undercontroll.application.port.out.InvoiceExtractionGateway;
import com.undercontroll.application.usecase.storage.StorageUploadService;
import com.undercontroll.domain.exception.InvalidStockImportException;
import com.undercontroll.domain.exception.InvalidUploadException;
import com.undercontroll.domain.model.stockimport.InvoiceFileType;
import com.undercontroll.domain.model.storage.StorageArea;
import com.undercontroll.application.dto.storage.UploadTicket;
import java.util.Locale;
import java.util.function.Supplier;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RequestStockImportUploadService implements RequestStockImportUploadUseCase {

    private final Supplier<InvoiceExtractionGateway> invoiceExtractionGateway;
    private final StorageUploadService uploads;

    @Override
    public UploadTicket execute(RequestStockImportUploadCommand input) {
        boolean xml = InvoiceFileType.fromMimeType(input.contentType() == null ? null
                : input.contentType().split(";", 2)[0].trim().toLowerCase(Locale.ROOT))
                .map(type -> type == InvoiceFileType.XML).orElse(false);
        if (!xml && invoiceExtractionGateway.get() == null) {
            throw new StockImportUnavailableException();
        }
        try {
            return uploads.request(StorageArea.STOCK_IMPORTS, input.contentType(), input.sizeBytes(), input.fileName(), null, null);
        } catch (InvalidUploadException ex) {
            throw new InvalidStockImportException(ex.getMessage());
        }
    }
}
