package com.undercontroll.application.usecase.chat;

import com.undercontroll.application.dto.chat.AnaChatSession;
import com.undercontroll.application.dto.chat.SendChatMessageCommand;
import com.undercontroll.application.dto.chat.SendChatMessageResult;
import com.undercontroll.application.port.out.AnaChatGateway;
import com.undercontroll.domain.model.chat.AnaReply;
import com.undercontroll.domain.model.chat.AnaTurnRequest;
import com.undercontroll.domain.model.chat.ConversationKey;
import com.undercontroll.domain.model.time.Deadline;
import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SendChatMessageImplTest {

    private static final AnaChatSession SESSION = new AnaChatSession(
            new ConversationKey(7, "kitchen"),
            new AnaTurnRequest("kitchen", "Oi", "briefing", List.of(), false, Deadline.after(Duration.ofSeconds(60))),
            null,
            true
    );

    @Mock
    private AnaTurnPreparer preparer;

    @Mock
    private AnaChatGateway gateway;

    @InjectMocks
    private SendChatMessageService useCase;

    @Test
    @DisplayName("replies through the prepared turn and records the outcome")
    void replies() {
        AnaReply reply = AnaReply.completed("Tem 2.");
        when(preparer.prepare("Oi", "kitchen")).thenReturn(SESSION);
        when(preparer.gateway()).thenReturn(gateway);
        when(gateway.reply(SESSION.turn())).thenReturn(reply);

        SendChatMessageResult output = useCase.execute(new SendChatMessageCommand("Oi", "kitchen"));

        assertEquals("kitchen", output.conversationId());
        assertSame(reply, output.reply());
        verify(preparer).finish(SESSION, reply);
    }

    @Test
    @DisplayName("returns the stored ids of both messages")
    void returnsIds() {
        AnaChatSession persisted = new AnaChatSession(SESSION.key(), SESSION.turn(), null, true, 55L, 100L);
        AnaReply reply = AnaReply.completed("Tem 2.");
        when(preparer.prepare("Oi", "kitchen")).thenReturn(persisted);
        when(preparer.gateway()).thenReturn(gateway);
        when(gateway.reply(persisted.turn())).thenReturn(reply);
        when(preparer.finish(persisted, reply)).thenReturn(101L);

        SendChatMessageResult output = useCase.execute(new SendChatMessageCommand("Oi", "kitchen"));

        assertEquals(100L, output.userMessageId());
        assertEquals(101L, output.assistantMessageId());
    }

    @Test
    @DisplayName("a failed reply still releases the conversation")
    void failureReleases() {
        when(preparer.prepare("Oi", "kitchen")).thenReturn(SESSION);
        when(preparer.gateway()).thenReturn(gateway);
        when(gateway.reply(SESSION.turn())).thenThrow(new IllegalStateException("down"));

        SendChatMessageCommand input = new SendChatMessageCommand("Oi", "kitchen");
        assertThrows(IllegalStateException.class, () -> useCase.execute(input));
        verify(preparer).finish(eq(SESSION), isNull());
    }
}
