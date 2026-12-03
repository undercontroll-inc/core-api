package com.undercontroll.application.usecase.order;

import com.undercontroll.application.port.in.order.ExportOrderUseCase;
import com.undercontroll.application.port.out.ObjectStorageGateway;
import com.undercontroll.application.port.out.PdfExportGateway;
import com.undercontroll.application.dto.order.ServiceOrderDocument;
import com.undercontroll.application.dto.order.ServiceOrderPartInfo;
import com.undercontroll.application.dto.order.ServiceOrderProductInfo;
import com.undercontroll.domain.model.ShopProfile;
import com.undercontroll.domain.model.order.Order;
import com.undercontroll.domain.model.storage.StorageArea;
import java.time.format.DateTimeFormatter;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExportOrderService implements ExportOrderUseCase {

    private final OrderAccess orderAccess;
    private final ShopProfile shopProfile;
    private final PdfExportGateway pdfExportGateway;
    private final ObjectStorageGateway storageGateway;

    @Override
    public byte[] execute(Integer orderId) {
        log.info("Exporting order {} to PDF", orderId);

        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        Order order = orderAccess.requireVisible(orderId);

        List<ServiceOrderProductInfo> produtos = order.getOrderItems().stream()
                .map(item -> new ServiceOrderProductInfo(
                        item.getType() + " " + item.getBrand() + " " + item.getModel(),
                        item.getVolt(),
                        item.getSeries()
                ))
                .toList();

        List<ServiceOrderPartInfo> pecas = order.getDemands().stream()
                .map(part -> new ServiceOrderPartInfo(
                        part.getQuantity(),
                        part.getComponent().getName(),
                        String.format("R$ %.2f", part.getComponent().getPrice() * part.getQuantity())
                ))
                .toList();

        final var receivedAt = order.getReceived_at() != null ? dtf.format(order.getReceived_at()) : null;
        final var completedAt = order.getCompletedAt() != null
                ? dtf.format(order.getCompletedAt().atZone(shopProfile.zone()))
                : order.getDeadline() != null ? dtf.format(order.getDeadline()) : null;

        ServiceOrderDocument document = new ServiceOrderDocument(
                order.getId().toString(),
                order.getId().toString(),
                order.getNf(),
                receivedAt,
                shopProfile.name(),
                produtos,
                order.getUser().getEmail(),
                order.getUser().getAddress(),
                order.getUser().getPhone(),
                receivedAt,
                pecas,
                String.format("R$ %.2f", order.calculateTotal()),
                completedAt,
                shopProfile.name(),
                order.isFabricGuarantee(),
                null,
                order.isReturnGuarantee()
        );

        byte[] pdfData = pdfExportGateway.exportOS(document);

        storageGateway.put(StorageArea.ORDER_EXPORTS, exportKey(order), pdfData, "application/pdf");

        return pdfData;
    }

    static String exportKey(Order order) {
        String nf = order.getNf();
        String prefix = StorageArea.ORDER_EXPORTS.policy().prefix() + "/";
        if (nf == null || nf.isBlank()) {
            return prefix + order.getId() + ".pdf";
        }
        return prefix + order.getId() + "-" + nf.trim().replaceAll("[^A-Za-z0-9_-]", "_") + ".pdf";
    }
}
