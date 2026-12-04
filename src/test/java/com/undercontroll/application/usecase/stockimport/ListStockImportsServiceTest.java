package com.undercontroll.application.usecase.stockimport;

import com.undercontroll.application.dto.stockimport.StockImportStatus;
import com.undercontroll.domain.model.stockimport.StockImport;
import com.undercontroll.domain.repository.StockImportRepository;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ListStockImportsServiceTest {
    @Test
    void filtersWithACappedLimitAndMapsTheMatchingImport() {
        var repository = mock(StockImportRepository.class);
        var status = com.undercontroll.domain.model.stockimport.StockImportStatus.READY;
        when(repository.findRecent(status, 50)).thenReturn(List.of(StockImport.builder().id(17L).status(status).build()));
        var results = new ListStockImportsService(repository).execute(StockImportStatus.READY, 100);
        assertThat(results).singleElement().satisfies(result -> {
            assertThat(result.id()).isEqualTo(17L);
            assertThat(result.status()).isEqualTo(StockImportStatus.READY);
        });
    }
}
