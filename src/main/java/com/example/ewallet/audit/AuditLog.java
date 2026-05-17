package com.example.ewallet.audit;

import java.math.BigDecimal;
import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "audit_logs")
public class AuditLog {

    @Id
    private String id;

    private Long transactionId;
    private Long fromAccountId;
    private Long toAccountId;
    private BigDecimal amount;
    private String auditCode;
    private Instant occurredAt;

    public AuditLog() {}

    public AuditLog(
        Long transactionId,
        Long fromAccountId,
        Long toAccountId,
        BigDecimal amount,
        String auditCode,
        Instant occurredAt
    ) {
        this.transactionId = transactionId;
        this.fromAccountId = fromAccountId;
        this.toAccountId = toAccountId;
        this.amount = amount;
        this.auditCode = auditCode;
        this.occurredAt = occurredAt;
    }

    public String getId() {
        return id;
    }

    public Long getTransactionId() {
        return transactionId;
    }

    public Long getFromAccountId() {
        return fromAccountId;
    }

    public Long getToAccountId() {
        return toAccountId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getAuditCode() {
        return auditCode;
    }

    public Instant getOccurredAt() {
        return occurredAt;
    }
}
