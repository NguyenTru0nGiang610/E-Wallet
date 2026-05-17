package com.example.ewallet.account;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WalletAccountService {

    private final WalletAccountRepository accountRepository;

    public WalletAccountService(WalletAccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Transactional
    public WalletAccountResponse create(CreateAccountRequest request) {
        WalletAccount account = new WalletAccount(request.ownerName(), request.initialBalance());
        return WalletAccountResponse.from(accountRepository.save(account));
    }

    @Transactional(readOnly = true)
    public WalletAccountResponse get(Long id) {
        return accountRepository
            .findById(id)
            .map(WalletAccountResponse::from)
            .orElseThrow(() -> new EntityNotFoundException("Wallet account not found: " + id));
    }
}
