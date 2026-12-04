package com.undercontroll.domain.service.text;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class TextNormalizationTest {

    @Test
    @DisplayName("firstNonBlank skips null, empty and blank values")
    void firstNonBlankSkipsEmpty() {
        assertEquals("AQ.key", TextNormalization.firstNonBlank("", "  ", "AQ.key"));
        assertEquals("from-env", TextNormalization.firstNonBlank(null, "from-env"));
        assertNull(TextNormalization.firstNonBlank(null, " "));
        assertNull(TextNormalization.firstNonBlank((String[]) null));
    }

    @Test
    @DisplayName("stripAccents removes combining marks and keeps null")
    void stripAccents() {
        assertEquals("Geladeira nao gela", TextNormalization.stripAccents("Geladeira não gela"));
        assertNull(TextNormalization.stripAccents(null));
    }

    @Test
    @DisplayName("normalize lowercases, drops punctuation and collapses whitespace")
    void normalize() {
        assertEquals("pedido 12 esta pronto", TextNormalization.normalize("  Pedido #12,   está PRONTO! "));
        assertEquals("", TextNormalization.normalize(null));
    }

    @Test
    @DisplayName("blankToNull strips values and maps blanks to null")
    void blankToNull() {
        assertEquals("Ana", TextNormalization.blankToNull("  Ana "));
        assertNull(TextNormalization.blankToNull(" "));
        assertNull(TextNormalization.blankToNull(null));
    }

    @Test
    @DisplayName("clip trims and cuts at the max length")
    void clip() {
        assertEquals("liquidificador", TextNormalization.clip(" liquidificador ", 28));
        assertEquals("abc", TextNormalization.clip("abc def", 4));
        assertNull(TextNormalization.clip(null, 4));
    }
}
