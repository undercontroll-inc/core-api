package com.undercontroll.application.dto.ticket;

import com.undercontroll.domain.support.Texts;
import java.util.UUID;
import java.util.regex.Pattern;
import com.undercontroll.domain.model.ticket.TicketOrigin;

public record CreateTicketCommand(String content, String screenOpened, String os, String deviceModel, String appVersion,
                                  String stackTrace, TicketOrigin origin, UUID clientReportId) {
    private static final Pattern HEADER = Pattern.compile("(?im)^(?:authorization|proxy-authorization|cookie|set-cookie)\\s*:[^\\r\\n]*");
    private static final Pattern SECRET = Pattern.compile("(?i)(?:bearer|basic)\\s+[\\w+/=.~-]+|[\"']?(?:access[_-]?token|refresh[_-]?token|api[_-]?key|password|secret|token)[\"']?\\s*[:=]\\s*(?:\"[^\"\\r\\n]*\"|'[^'\\r\\n]*'|[^\\s&,;}]+)");

    public CreateTicketCommand {
        content = redact(content);
        screenOpened = redact(screenOpened);
        os = redact(os);
        deviceModel = redact(deviceModel);
        appVersion = redact(appVersion);
        stackTrace = redact(stackTrace);
    }

    private static String redact(String text) {
        String value = Texts.blankToNull(text);
        return value == null ? null : SECRET.matcher(HEADER.matcher(value).replaceAll("***")).replaceAll("***");
    }
}
