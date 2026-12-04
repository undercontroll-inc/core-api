package com.undercontroll.application.usecase.order;

import com.undercontroll.domain.exception.InvalidLabelReadingException;
import com.undercontroll.domain.exception.InvalidUploadException;
import com.undercontroll.application.exception.LabelReadingUnavailableException;
import com.undercontroll.application.port.out.LabelExtractionGateway;
import com.undercontroll.domain.model.storage.StorageArea;
import com.undercontroll.application.dto.storage.UploadTicket;
import com.undercontroll.application.port.in.order.RequestLabelUploadUseCase;
import com.undercontroll.application.usecase.storage.StorageUploadService;
import java.util.function.Supplier;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RequestLabelUploadService implements RequestLabelUploadUseCase {

    private final Supplier<LabelExtractionGateway> gateway;
    private final StorageUploadService uploads;

    @Override
    public UploadTicket execute(String contentType, Long sizeBytes) {
        if (gateway.get() == null) {
            throw new LabelReadingUnavailableException();
        }
        try {
            return uploads.request(StorageArea.LABEL_SCANS, contentType, sizeBytes, null, null, null);
        } catch (InvalidUploadException ex) {
            throw new InvalidLabelReadingException(ex.getMessage());
        }
    }
}
