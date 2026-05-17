package com.example.ewallet.audit;

import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface AuditLogRepository extends MongoRepository<AuditLog, String> {
    Optional<AuditLog> findByAuditCode(String auditCode);
}
