package com.undercontroll.infrastructure.ai;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.undercontroll.domain.model.insight.InsightDraft;
import com.undercontroll.domain.model.insight.InsightDraftItem;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JacksonInsightDraftCodecTest {

    private final JacksonInsightDraftCodecAdapter codec = new JacksonInsightDraftCodecAdapter(new ObjectMapper());

    @Test
    @DisplayName("stores the draft in the same JSON shape the model returns")
    void roundTrip() {
        InsightDraft draft = new InsightDraft(List.of(new InsightDraftItem("A:1", "{{assunto}} subiu.", "Estocar.")));

        String json = codec.encode(draft);

        assertEquals("{\"insights\":[{\"candidate_id\":\"A:1\",\"text\":\"{{assunto}} subiu.\",\"action\":\"Estocar.\"}]}", json);
        assertEquals(draft, codec.decode(json));
        assertEquals(new InsightDraft(List.of()), codec.decode("{}"));
        assertThrows(IllegalStateException.class, () -> codec.decode("{"));
    }
}
