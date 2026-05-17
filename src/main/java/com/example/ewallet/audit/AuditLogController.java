package com.example.ewallet.audit;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/audit-logs")
public class AuditLogController {

    private final AuditLogService auditLogService;

    public AuditLogController(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    @GetMapping
    List<AuditLogResponse> list() {
        return auditLogService.list();
    }

    @GetMapping("/parse/{auditCode}")
    ParsedAuditCode parse(@PathVariable String auditCode) {
        return auditLogService.parse(auditCode);
    }
}
