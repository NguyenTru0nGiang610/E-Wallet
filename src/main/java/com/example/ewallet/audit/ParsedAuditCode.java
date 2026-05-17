package com.example.ewallet.audit;

import java.time.LocalDate;

public record ParsedAuditCode(
    LocalDate date,
    Long fromAccountId,
    Long toAccountId,
    String uniqueSuffix
) {}
