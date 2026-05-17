package com.example.ewallet.transaction;

import java.math.BigDecimal;
import java.time.Instant;

public record TransferCompletedEvent(
    Long transactionId,
    Long fromAccountId,
    Long toAccountId,
    BigDecimal amount,
    String auditCode,
    Instant occurredAt
) {}
