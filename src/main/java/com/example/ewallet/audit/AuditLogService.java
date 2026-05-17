package com.example.ewallet.audit;

import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;
    private final AuditCodeParser auditCodeParser;

    public AuditLogService(AuditLogRepository auditLogRepository, AuditCodeParser auditCodeParser) {
        this.auditLogRepository = auditLogRepository;
        this.auditCodeParser = auditCodeParser;
    }

    public List<AuditLogResponse> list() {
        return auditLogRepository
            .findAll(Sort.by(Sort.Direction.DESC, "occurredAt"))
            .stream()
            .map(AuditLogResponse::from)
            .toList();
    }

    public ParsedAuditCode parse(String auditCode) {
        return auditCodeParser.parse(auditCode);
    }
}
