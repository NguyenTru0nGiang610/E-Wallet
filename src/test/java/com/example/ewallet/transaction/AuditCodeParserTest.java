package com.example.ewallet.transaction;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.ewallet.audit.AuditCodeParser;
import com.example.ewallet.audit.ParsedAuditCode;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class AuditCodeParserTest {

    private final AuditCodeParser parser = new AuditCodeParser();

    @Test
    void parsesSemanticAuditCode() {
        ParsedAuditCode parsed = parser.parse("TRX-20260517-FROM1-TO2-ABCDEF12");

        assertThat(parsed.date()).isEqualTo(LocalDate.of(2026, 5, 17));
        assertThat(parsed.fromAccountId()).isEqualTo(1L);
        assertThat(parsed.toAccountId()).isEqualTo(2L);
        assertThat(parsed.uniqueSuffix()).isEqualTo("ABCDEF12");
    }

    @Test
    void rejectsInvalidAuditCode() {
        assertThatThrownBy(() -> parser.parse("invalid-code"))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Invalid audit code");
    }
}
