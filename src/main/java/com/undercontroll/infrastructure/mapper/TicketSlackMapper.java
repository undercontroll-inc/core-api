package com.undercontroll.infrastructure.mapper;

import com.undercontroll.domain.model.Ticket;
import com.undercontroll.infrastructure.rest.slack.SlackBlock;
import com.undercontroll.infrastructure.rest.slack.SlackElement;
import com.undercontroll.infrastructure.rest.slack.SlackMessage;
import com.undercontroll.infrastructure.rest.slack.SlackText;
import org.springframework.stereotype.Component;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Component
public class TicketSlackMapper {

    public SlackMessage toSlackMessage(Ticket ticket) {

        List<SlackBlock> blocks = new ArrayList<>();

        // Header
        blocks.add(SlackBlock.builder()
                .type("header")
                .text(plainText("🎫 Novo chamado aberto"))
                .build());

        // Descrição
        blocks.add(section("Origem: " + ticket.getOrigin()));
        blocks.add(section("Descrição do problema\n" +
                value(ticket.getContent())));

        // Informações do usuário
        blocks.add(divider());

        blocks.add(section("Informações do usuário"));

        blocks.add(fields(
                field("User ID", ticket.getUserId()),
                field("Telefone", ticket.getUserPhone()),
                field("E-mail", ticket.getUserEmail())
        ));

        // Informações do dispositivo
        blocks.add(divider());

        blocks.add(section("Informações do dispositivo"));

        blocks.add(fields(
                field("Tela aberta", ticket.getScreenOpened()),
                field("Sistema operacional", ticket.getOs()),
                field("Dispositivo", ticket.getDeviceModel()),
                field("Versão do aplicativo", ticket.getAppVersion())
        ));

        // Stack trace
        if (hasValue(ticket.getStackTrace())) {
            blocks.add(divider());

            blocks.add(section(
                    "Stack trace\n" +
                            truncate(ticket.getStackTrace(), 2500)
            ));
        }

        // Identificação e data
        blocks.add(divider());

        blocks.add(context(
                "ID: " + ticket.getId()
        ));

        blocks.add(context(
                "Aberto em: " + format(ticket.getOpenedAt())
        ));

        return SlackMessage.builder()
                .text("Novo chamado aberto: " + ticket.getId())
                .blocks(blocks)
                .build();
    }

    private SlackBlock section(String text) {
        return SlackBlock.builder()
                .type("section")
                .text(plainText(truncate(text, 2900)))
                .build();
    }

    private SlackBlock fields(SlackText... fields) {
        return SlackBlock.builder()
                .type("section")
                .fields(Arrays.asList(fields))
                .build();
    }

    private SlackBlock divider() {
        return SlackBlock.builder()
                .type("divider")
                .build();
    }

    private SlackBlock context(String text) {
        return SlackBlock.builder()
                .type("context")
                .elements(List.of(
                        SlackElement.builder()
                                .type("mrkdwn")
                                .text(text)
                                .build()
                ))
                .build();
    }

    private SlackText field(String label, Object value) {
        return plainText(label + "\n" + value(value));
    }


    private SlackText plainText(String text) {
        return SlackText.builder()
                .type("plain_text")
                .text(text)
                .emoji(true)
                .build();
    }

    private String value(Object value) {
        return value == null ? "Não informado" : value.toString();
    }

    private boolean hasValue(String value) {
        return value != null && !value.isBlank();
    }

    private String format(Instant date) {
        return date == null
                ? "Não informado"
                : DateTimeFormatter.ISO_INSTANT.format(date);
    }

    private String truncate(String text, int maxLength) {
        if (text == null) return "";
        return text.length() > maxLength
                ? text.substring(0, maxLength) + "\n... (truncado)"
                : text;
    }
}
