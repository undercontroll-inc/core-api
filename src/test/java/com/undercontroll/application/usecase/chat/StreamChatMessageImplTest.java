package com.undercontroll.application.usecase.chat;

import com.undercontroll.application.dto.chat.AnaChatSession;
import com.undercontroll.application.exception.AnaUnavailableException;
import com.undercontroll.application.port.in.chat.ChatStreamSink;
import com.undercontroll.application.port.out.AnaChatGateway;
import com.undercontroll.domain.model.chat.AnaReply;
import com.undercontroll.domain.model.chat.AnaTurnRequest;
import com.undercontroll.domain.model.chat.ConversationKey;
import com.undercontroll.domain.model.time.Deadline;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StreamChatMessageImplTest {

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
    private StreamChatMessageService useCase;

    @Test
    @DisplayName("prepare delegates to the turn preparer")
    void prepares() {
        when(preparer.prepare("Oi", "kitchen")).thenReturn(SESSION);

        assertSame(SESSION, useCase.prepare("Oi", "kitchen"));
    }

    @Test
    @DisplayName("completed streams are recorded before done reaches the client")
    void completedIsRecorded() {
        StreamChatMessageImplTestRecordingSink sink = new StreamChatMessageImplTestRecordingSink();
        ChatStreamSink wrapped = stream(sink);

        wrapped.delta("Tem ");
        wrapped.complete("Tem 2.");
        sink.cancel.run();

        assertEquals(List.of("start:kitchen", "status:generating", "delta:Tem ", "done:Tem 2.", "cancelled"), sink.recordedEvents);
        verify(preparer).finish(SESSION, AnaReply.completed("Tem 2."));
        verify(preparer, never()).abandon(any());
    }

    @Test
    @DisplayName("partial replies are stored as partial; errors and cancels without content only release once")
    void nonCompletedReplies() {
        StreamChatMessageImplTestRecordingSink partialSink = new StreamChatMessageImplTestRecordingSink();
        stream(partialSink).partial("Tem", "max_tokens");
        StreamChatMessageImplTestRecordingSink errorSink = new StreamChatMessageImplTestRecordingSink();
        stream(errorSink).error("CHAT_UNAVAILABLE", "x");
        StreamChatMessageImplTestRecordingSink cancelSink = new StreamChatMessageImplTestRecordingSink();
        stream(cancelSink);
        cancelSink.cancel.run();
        cancelSink.cancel.run();

        assertEquals("partial:max_tokens:Tem", partialSink.recordedEvents.getLast());
        assertEquals("error:CHAT_UNAVAILABLE", errorSink.recordedEvents.getLast());
        verify(preparer).finish(SESSION, AnaReply.partial("Tem", "max_tokens"));
        verify(preparer, times(2)).abandon(SESSION);
    }

    @Test
    @DisplayName("a cancel or error after streamed text stores what the user already saw as partial")
    void streamedTextIsKept() {
        StreamChatMessageImplTestRecordingSink cancelSink = new StreamChatMessageImplTestRecordingSink();
        ChatStreamSink canceled = stream(cancelSink);
        canceled.delta("Tem ");
        canceled.delta("dois");
        cancelSink.cancel.run();
        StreamChatMessageImplTestRecordingSink errorSink = new StreamChatMessageImplTestRecordingSink();
        ChatStreamSink failed = stream(errorSink);
        failed.delta("Parcial");
        failed.error("CHAT_TIMEOUT", "x");

        verify(preparer).finish(SESSION, AnaReply.partial("Tem dois", "canceled"));
        verify(preparer).finish(SESSION, AnaReply.partial("Parcial", "chat_timeout"));
        verify(preparer, never()).abandon(any());
    }

    @Test
    @DisplayName("stored ids reach the client on start and done")
    void idsReachClient() {
        AnaChatSession persisted = new AnaChatSession(SESSION.key(), SESSION.turn(), null, true, 55L, 100L);
        when(preparer.gateway()).thenReturn(gateway);
        when(preparer.finish(persisted, AnaReply.completed("Tem 2."))).thenReturn(101L);
        List<String> events = new ArrayList<>();
        ChatStreamSink client = new StreamChatMessageImplTestRecordingSink() {
            @Override
            public void start(String conversationId, Long userMessageId) {
                events.add("start:" + userMessageId);
            }

            @Override
            public void complete(String fullContent, Long messageId) {
                events.add("done:" + messageId);
            }
        };
        ArgumentCaptor<ChatStreamSink> wrapped = ArgumentCaptor.forClass(ChatStreamSink.class);

        useCase.stream(persisted, client);
        verify(gateway).streamReply(eq(persisted.turn()), wrapped.capture());
        wrapped.getValue().complete("Tem 2.");

        assertEquals(List.of("start:100", "done:101"), events);
    }

    @Test
    @DisplayName("emits an error event and releases the conversation when the gateway disappears")
    void gatewayMissing() {
        when(preparer.gateway()).thenThrow(new AnaUnavailableException());
        StreamChatMessageImplTestRecordingSink sink = new StreamChatMessageImplTestRecordingSink();

        useCase.stream(SESSION, sink);

        assertEquals(List.of("error:CHAT_UNAVAILABLE"), sink.recordedEvents);
        verify(preparer).abandon(SESSION);
    }

    private ChatStreamSink stream(StreamChatMessageImplTestRecordingSink sink) {
        when(preparer.gateway()).thenReturn(gateway);
        ArgumentCaptor<ChatStreamSink> wrapped = ArgumentCaptor.forClass(ChatStreamSink.class);
        useCase.stream(SESSION, sink);
        verify(gateway, atLeastOnce()).streamReply(eq(SESSION.turn()), wrapped.capture());
        ChatStreamSink last = wrapped.getValue();
        last.onCancel(() -> sink.recordedEvents.add("cancelled"));
        return last;
    }

}
