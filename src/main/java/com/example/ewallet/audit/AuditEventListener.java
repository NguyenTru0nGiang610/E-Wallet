package com.example.ewallet.audit;

import com.example.ewallet.transaction.TransferCompletedEvent;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class AuditEventListener {

    private final AuditLogRepository auditLogRepository;

    public AuditEventListener(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleTransferCompleted(TransferCompletedEvent event) {
        auditLogRepository.save(
            new AuditLog(
                event.transactionId(),
                event.fromAccountId(),
                event.toAccountId(),
                event.amount(),
                event.auditCode(),
                event.occurredAt()
            )
        );
    }
}
