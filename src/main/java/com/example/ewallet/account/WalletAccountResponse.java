package com.example.ewallet.account;

import java.math.BigDecimal;
import java.time.Instant;

public record WalletAccountResponse(
    Long id,
    String ownerName,
    BigDecimal balance,
    Instant createdAt
) {
    public static WalletAccountResponse from(WalletAccount account) {
        return new WalletAccountResponse(
            account.getId(),
            account.getOwnerName(),
            account.getBalance(),
            account.getCreatedAt()
        );
    }
}
