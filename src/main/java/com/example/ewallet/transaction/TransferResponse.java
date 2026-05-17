package com.example.ewallet.transaction;

import java.math.BigDecimal;
import java.time.Instant;

public record TransferResponse(
    Long transactionId,
    Long fromAccountId,
    Long toAccountId,
    BigDecimal amount,
    String auditCode,
    TransactionStatus status,
    Instant createdAt
) {
    public static TransferResponse from(WalletTransaction transaction) {
        return new TransferResponse(
            transaction.getId(),
            transaction.getFromAccountId(),
            transaction.getToAccountId(),
            transaction.getAmount(),
            transaction.getAuditCode(),
            transaction.getStatus(),
            transaction.getCreatedAt()
        );
    }
}
