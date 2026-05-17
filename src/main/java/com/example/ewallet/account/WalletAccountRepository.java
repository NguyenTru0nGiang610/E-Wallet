package com.example.ewallet.account;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface WalletAccountRepository extends JpaRepository<WalletAccount, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select account from WalletAccount account where account.id = :id")
    Optional<WalletAccount> findByIdForUpdate(Long id);
}
