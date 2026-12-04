package com.undercontroll.infrastructure.pdf;

import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import java.io.ByteArrayOutputStream;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class PdfInspectorTest {
    @Test
    void distinguishesUnreadableFilesFromMultiPageDocuments() {
        var bytes = new ByteArrayOutputStream();
        try (var pdf = new PdfDocument(new PdfWriter(bytes))) {
            pdf.addNewPage();
            pdf.addNewPage();
        }
        var inspector = new ITextPdfInspectorGatewayAdapter();
        assertThat(inspector.pageCount(bytes.toByteArray())).hasValue(2);
        assertThat(inspector.pageCount(new byte[0])).isEmpty();
    }
}
