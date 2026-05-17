package com.example.ewallet.audit;

import java.math.BigDecimal;
import java.time.Instant;

public record AuditLogResponse(
    String id,
    Long transactionId,
    Long fromAccountId,
    Long toAccountId,
    BigDecimal amount,
    String auditCode,
    Instant occurredAt
) {
    public static AuditLogResponse from(AuditLog auditLog) {
        return new AuditLogResponse(
            auditLog.getId(),
            auditLog.getTransactionId(),
            auditLog.getFromAccountId(),
            auditLog.getToAccountId(),
            auditLog.getAmount(),
            auditLog.getAuditCode(),
            auditLog.getOccurredAt()
        );
    }
}
