package com.example.ewallet.audit;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

@Component
public class AuditCodeParser {

    private static final Pattern AUDIT_CODE_PATTERN = Pattern.compile(
        "^TRX-(?<date>\\d{8})-FROM(?<from>\\d+)-TO(?<to>\\d+)-(?<suffix>[A-F0-9]{8})$"
    );
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.BASIC_ISO_DATE;

    public ParsedAuditCode parse(String auditCode) {
        Matcher matcher = AUDIT_CODE_PATTERN.matcher(auditCode);
        if (!matcher.matches()) {
            throw new IllegalArgumentException("Invalid audit code: " + auditCode);
        }
        return new ParsedAuditCode(
            LocalDate.parse(matcher.group("date"), DATE_FORMAT),
            Long.valueOf(matcher.group("from")),
            Long.valueOf(matcher.group("to")),
            matcher.group("suffix")
        );
    }
}
