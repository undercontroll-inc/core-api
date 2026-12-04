package com.undercontroll.presentation.rest.controller;

import com.undercontroll.application.dto.stockimport.RequestStockImportUploadCommand;
import com.undercontroll.presentation.rest.response.stockimport.StockImportDto;
import com.undercontroll.presentation.rest.request.stockimport.StockImportReviewRequest;
import com.undercontroll.presentation.rest.response.stockimport.StockImportSummaryDto;
import com.undercontroll.presentation.rest.request.storage.UploadReference;
import com.undercontroll.presentation.rest.request.storage.UploadRequest;
import com.undercontroll.presentation.rest.response.storage.UploadTicketDto;
import com.undercontroll.presentation.rest.mapper.StockImportDtoMapper;
import com.undercontroll.presentation.rest.mapper.UploadDtoMapper;
import com.undercontroll.application.port.in.stockimport.CancelStockImportUseCase;
import com.undercontroll.application.port.in.stockimport.ConfirmStockImportUseCase;
import com.undercontroll.application.port.in.stockimport.CreateStockImportUseCase;
import com.undercontroll.application.port.in.stockimport.GetStockImportUseCase;
import com.undercontroll.application.port.in.stockimport.ListStockImportsUseCase;
import com.undercontroll.application.port.in.stockimport.RequestStockImportUploadUseCase;
import com.undercontroll.application.port.in.stockimport.RetryStockImportUseCase;
import com.undercontroll.application.port.in.stockimport.UpdateStockImportUseCase;
import com.undercontroll.application.dto.stockimport.StockImportStatus;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class StockImportController implements StockImportApi {

    private final CreateStockImportUseCase createStockImportPort;
    private final ListStockImportsUseCase listStockImportsPort;
    private final GetStockImportUseCase getStockImportPort;
    private final UpdateStockImportUseCase updateStockImportPort;
    private final ConfirmStockImportUseCase confirmStockImportPort;
    private final RetryStockImportUseCase retryStockImportPort;
    private final CancelStockImportUseCase cancelStockImportPort;
    private final StockImportDtoMapper mapper;
    private final RequestStockImportUploadUseCase requestStockImportUploadPort;
    private final UploadDtoMapper uploadMapper;

    @Override
    public ResponseEntity<UploadTicketDto> requestUpload(UploadRequest request) {
        UploadRequest body = request == null ? new UploadRequest(null, null, null) : request;
        return ResponseEntity.status(HttpStatus.CREATED).body(uploadMapper.toDto(requestStockImportUploadPort.execute(
                new RequestStockImportUploadCommand(body.contentType(), body.sizeBytes(), body.fileName()))));
    }

    @Override
    public ResponseEntity<StockImportDto> create(UploadReference request) {
        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(mapper.toDto(createStockImportPort.execute(request == null ? null : request.uploadId())));
    }

    @Override
    public ResponseEntity<List<StockImportSummaryDto>> list(StockImportStatus status, Integer limit) {
        return ResponseEntity.ok(listStockImportsPort.execute(status, limit).stream().map(mapper::toSummary).toList());
    }

    @Override
    public ResponseEntity<StockImportDto> get(Long importId) {
        return ResponseEntity.ok(mapper.toDto(getStockImportPort.execute(importId)));
    }

    @Override
    public ResponseEntity<StockImportDto> update(Long importId, StockImportReviewRequest request) {
        return ResponseEntity.ok(mapper.toDto(updateStockImportPort.execute(importId, mapper.toReview(request))));
    }

    @Override
    public ResponseEntity<StockImportDto> confirm(Long importId, StockImportReviewRequest request) {
        return ResponseEntity.ok(mapper.toDto(confirmStockImportPort.execute(importId, mapper.toReview(request))));
    }

    @Override
    public ResponseEntity<StockImportDto> retry(Long importId) {
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(mapper.toDto(retryStockImportPort.execute(importId)));
    }

    @Override
    public ResponseEntity<Void> cancel(Long importId) {
        cancelStockImportPort.execute(importId);
        return ResponseEntity.noContent().build();
    }
}
