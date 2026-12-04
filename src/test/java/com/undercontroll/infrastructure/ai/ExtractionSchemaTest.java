package com.undercontroll.infrastructure.ai;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ExtractionSchemaTest {
    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void invoiceRequiresEveryItemFieldAndRejectsUnknownFields() throws Exception {
        var schema = mapper.readTree(InvoiceExtractionSchema.json(mapper));
        assertThat(schema.path("additionalProperties").asBoolean()).isFalse();
        var item = schema.at("/properties/items/items");
        assertThat(item.path("required")).containsExactlyElementsOf(
                mapper.readTree("[\"supplier_code\",\"description\",\"quantity\",\"unit\",\"unit_price\",\"total\",\"confidence\"]"));
        assertThat(item.path("additionalProperties").asBoolean()).isFalse();
    }

    @Test
    void labelSchemaPreservesTheModelContract() throws Exception {
        var schema = mapper.readTree(LabelExtractionSchema.json(mapper));
        assertThat(schema.path("required").size()).isEqualTo(7);
        assertThat(schema.at("/properties/is_label/type").asText()).isEqualTo("boolean");
        assertThat(schema.at("/properties/brand/type").toString()).isEqualTo("[\"string\",\"null\"]");
    }
}
