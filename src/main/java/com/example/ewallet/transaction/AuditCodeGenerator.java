package com.example.ewallet.transaction;

import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class AuditCodeGenerator {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.BASIC_ISO_DATE;

    private final Clock clock;

    public AuditCodeGenerator(Clock clock) {
        this.clock = clock;
    }

    public String generate(Long fromAccountId, Long toAccountId) {
        String date = LocalDate.now(clock).format(DATE_FORMAT);
        String suffix = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return "TRX-" + date + "-FROM" + fromAccountId + "-TO" + toAccountId + "-" + suffix;
    }
}
