package com.example.ewallet.transaction;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.ewallet.account.WalletAccount;
import com.example.ewallet.account.WalletAccountRepository;
import com.example.ewallet.audit.AuditLog;
import com.example.ewallet.audit.AuditLogRepository;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(
    properties = {
        "spring.datasource.url=jdbc:h2:mem:ewallet-test;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.main.allow-bean-definition-overriding=true",
        "ewallet.mongo.repositories.enabled=false",
        "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.MongoAutoConfiguration,org.springframework.boot.autoconfigure.data.mongo.MongoDataAutoConfiguration,org.springframework.boot.autoconfigure.data.mongo.MongoRepositoriesAutoConfiguration",
    }
)
class TransferServiceTest {

    @Autowired
    private WalletAccountRepository accountRepository;

    @Autowired
    private TransferService transferService;

    @Autowired
    private RecordedAuditLogs recordedAuditLogs;

    @Test
    void transferMovesMoneyAtomicallyAndCreatesAuditEvent() {
        WalletAccount alice = accountRepository.save(
            new WalletAccount("Alice", new BigDecimal("100.00"))
        );
        WalletAccount bob = accountRepository.save(
            new WalletAccount("Bob", new BigDecimal("20.00"))
        );

        TransferResponse response = transferService.transfer(
            new TransferRequest(alice.getId(), bob.getId(), new BigDecimal("30.00"))
        );

        WalletAccount updatedAlice = accountRepository.findById(alice.getId()).orElseThrow();
        WalletAccount updatedBob = accountRepository.findById(bob.getId()).orElseThrow();

        assertThat(response.status()).isEqualTo(TransactionStatus.COMPLETED);
        assertThat(response.auditCode()).startsWith("TRX-");
        assertThat(updatedAlice.getBalance()).isEqualByComparingTo("70.00");
        assertThat(updatedBob.getBalance()).isEqualByComparingTo("50.00");
        assertThat(recordedAuditLogs.all()).hasSize(1);
        assertThat(recordedAuditLogs.all().get(0).getAuditCode()).isEqualTo(response.auditCode());
    }

    @Test
    void transferRollsBackWhenBalanceIsInsufficient() {
        WalletAccount alice = accountRepository.save(
            new WalletAccount("Alice", new BigDecimal("10.00"))
        );
        WalletAccount bob = accountRepository.save(
            new WalletAccount("Bob", new BigDecimal("20.00"))
        );

        assertThatThrownBy(() ->
            transferService.transfer(
                new TransferRequest(alice.getId(), bob.getId(), new BigDecimal("30.00"))
            )
        )
            .isInstanceOf(IllegalStateException.class)
            .hasMessageContaining("Insufficient balance");

        WalletAccount unchangedAlice = accountRepository.findById(alice.getId()).orElseThrow();
        WalletAccount unchangedBob = accountRepository.findById(bob.getId()).orElseThrow();

        assertThat(unchangedAlice.getBalance()).isEqualByComparingTo("10.00");
        assertThat(unchangedBob.getBalance()).isEqualByComparingTo("20.00");
    }

    @Test
    void transferRejectsSameSourceAndDestination() {
        WalletAccount alice = accountRepository.save(
            new WalletAccount("Alice", new BigDecimal("100.00"))
        );

        assertThatThrownBy(() ->
            transferService.transfer(
                new TransferRequest(alice.getId(), alice.getId(), new BigDecimal("10.00"))
            )
        )
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("same wallet account");
    }

    @TestConfiguration
    static class TestAuditRepositoryConfig {

        @Bean
        RecordedAuditLogs recordedAuditLogs() {
            return new RecordedAuditLogs();
        }

        @Bean("auditLogRepository")
        @Primary
        AuditLogRepository auditLogRepository(RecordedAuditLogs recordedAuditLogs) {
            return (AuditLogRepository) Proxy.newProxyInstance(
                AuditLogRepository.class.getClassLoader(),
                new Class<?>[] {AuditLogRepository.class},
                (proxy, method, args) -> {
                    if ("save".equals(method.getName())) {
                        return recordedAuditLogs.save((AuditLog) args[0]);
                    }
                    if ("findAll".equals(method.getName())) {
                        return recordedAuditLogs.all();
                    }
                    if ("findByAuditCode".equals(method.getName())) {
                        return recordedAuditLogs.findByAuditCode((String) args[0]);
                    }
                    if ("count".equals(method.getName())) {
                        return (long) recordedAuditLogs.all().size();
                    }
                    if ("toString".equals(method.getName())) {
                        return "InMemoryAuditLogRepository";
                    }
                    if ("hashCode".equals(method.getName())) {
                        return System.identityHashCode(proxy);
                    }
                    if ("equals".equals(method.getName())) {
                        return proxy == args[0];
                    }
                    if (method.getReturnType().equals(boolean.class)) {
                        return false;
                    }
                    if (method.getReturnType().equals(void.class)) {
                        return null;
                    }
                    if (Optional.class.isAssignableFrom(method.getReturnType())) {
                        return Optional.empty();
                    }
                    if (List.class.isAssignableFrom(method.getReturnType())) {
                        return List.of();
                    }
                    return null;
                }
            );
        }
    }

    static class RecordedAuditLogs {

        private final List<AuditLog> auditLogs = new ArrayList<>();

        AuditLog save(AuditLog auditLog) {
            auditLogs.add(auditLog);
            return auditLog;
        }

        List<AuditLog> all() {
            return List.copyOf(auditLogs);
        }

        Optional<AuditLog> findByAuditCode(String auditCode) {
            return auditLogs
                .stream()
                .filter(auditLog -> auditLog.getAuditCode().equals(auditCode))
                .findFirst();
        }
    }
}
