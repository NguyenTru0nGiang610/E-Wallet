package com.example.ewallet.transaction;

import com.example.ewallet.account.WalletAccount;
import com.example.ewallet.account.WalletAccountRepository;
import jakarta.persistence.EntityNotFoundException;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TransferService {

    private final WalletAccountRepository accountRepository;
    private final WalletTransactionRepository transactionRepository;
    private final AuditCodeGenerator auditCodeGenerator;
    private final ApplicationEventPublisher eventPublisher;

    public TransferService(
        WalletAccountRepository accountRepository,
        WalletTransactionRepository transactionRepository,
        AuditCodeGenerator auditCodeGenerator,
        ApplicationEventPublisher eventPublisher
    ) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.auditCodeGenerator = auditCodeGenerator;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public TransferResponse transfer(TransferRequest request) {
        validateRequest(request);

        List<Long> lockOrder = List.of(request.fromAccountId(), request.toAccountId())
            .stream()
            .sorted(Comparator.naturalOrder())
            .toList();

        WalletAccount firstLocked = findForUpdate(lockOrder.get(0));
        WalletAccount secondLocked = findForUpdate(lockOrder.get(1));
        WalletAccount fromAccount = firstLocked.getId().equals(request.fromAccountId())
            ? firstLocked
            : secondLocked;
        WalletAccount toAccount = firstLocked.getId().equals(request.toAccountId())
            ? firstLocked
            : secondLocked;

        fromAccount.debit(request.amount());
        toAccount.credit(request.amount());

        String auditCode = auditCodeGenerator.generate(
            request.fromAccountId(),
            request.toAccountId()
        );
        WalletTransaction transaction = transactionRepository.save(
            new WalletTransaction(
                request.fromAccountId(),
                request.toAccountId(),
                request.amount(),
                auditCode
            )
        );

        eventPublisher.publishEvent(
            new TransferCompletedEvent(
                transaction.getId(),
                request.fromAccountId(),
                request.toAccountId(),
                request.amount(),
                auditCode,
                Instant.now()
            )
        );

        return TransferResponse.from(transaction);
    }

    private void validateRequest(TransferRequest request) {
        if (request.fromAccountId().equals(request.toAccountId())) {
            throw new IllegalArgumentException("Cannot transfer to the same wallet account");
        }
    }

    private WalletAccount findForUpdate(Long accountId) {
        return accountRepository
            .findByIdForUpdate(accountId)
            .orElseThrow(() ->
                new EntityNotFoundException("Wallet account not found: " + accountId)
            );
    }
}
