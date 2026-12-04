package com.undercontroll.application.usecase.chat;

import com.undercontroll.application.dto.chat.AnaChatSession;
import com.undercontroll.application.exception.AnaUnavailableException;
import com.undercontroll.application.exception.ConversationBusyException;
import com.undercontroll.application.exception.ConversationMemoryUnavailableException;
import com.undercontroll.application.port.out.AnaChatGateway;
import com.undercontroll.application.port.out.ConversationMemoryGateway;
import com.undercontroll.application.port.out.ConversationListVersionGateway;
import com.undercontroll.application.port.out.ConversationLock;
import com.undercontroll.application.port.out.CurrentUserIdGateway;
import com.undercontroll.application.port.in.chat.LoadShopSnapshotUseCase;
import com.undercontroll.domain.model.User;
import com.undercontroll.domain.model.chat.AnaReply;
import com.undercontroll.domain.model.chat.AnaReplyState;
import com.undercontroll.domain.model.chat.AnaTurnRequest;
import com.undercontroll.domain.model.chat.AppendedMessage;
import com.undercontroll.domain.model.chat.ChatMessage;
import com.undercontroll.domain.model.chat.ChatMessageRole;
import com.undercontroll.domain.model.chat.Conversation;
import com.undercontroll.domain.model.chat.ConversationKey;
import com.undercontroll.domain.model.chat.ShopSnapshot;
import com.undercontroll.domain.model.chat.StoredChatMessage;
import com.undercontroll.domain.model.chat.TitleSource;
import com.undercontroll.domain.model.order.Order;
import com.undercontroll.domain.model.order.OrderItem;
import com.undercontroll.domain.model.order.OrderStatus;
import com.undercontroll.domain.repository.ConversationRepository;
import com.undercontroll.domain.repository.OrderRepository;
import com.undercontroll.domain.model.time.Deadline;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AnaTurnPreparerTest {

    private static final ConversationKey KEY = new ConversationKey(7, "kitchen");
    private static final Duration LOCK_TTL = Duration.ofSeconds(90);
    private static final Instant NOW = Instant.parse("2026-11-07T12:00:00Z");
    private static final Conversation CONVERSATION = new Conversation(
            55L, 7, "kitchen", "Oi", TitleSource.AUTO, "Oi", 1, 1, NOW, NOW, NOW);

    @Mock
    private Supplier<AnaChatGateway> anaChatGateway;
    @Mock
    private AnaChatGateway gateway;
    @Mock
    private CurrentUserIdGateway currentUserIdPort;
    @Mock
    private LoadShopSnapshotUseCase shopSnapshotLoader;
    @Mock
    private OrderRepository orderGateway;
    @Mock
    private ConversationMemoryGateway memory;
    @Mock
    private ConversationLock lock;
    @Mock
    private ConversationRepository conversations;
    @Mock
    private ConversationListVersionGateway listVersion;

    private AnaTurnPreparer preparer;

    @BeforeEach
    void setUp() {
        preparer = new AnaTurnPreparer(anaChatGateway, currentUserIdPort, shopSnapshotLoader, orderGateway, memory,
                conversations, listVersion, Clock.fixed(NOW, ZoneOffset.UTC), LOCK_TTL, Duration.ofSeconds(60), 10);
    }

    @Test
    @DisplayName("reads history once and uses it for cited orders and the web search decision")
    void preparesTurnFromHistory() {
        ready();
        when(memory.tryLock(KEY, LOCK_TTL)).thenReturn(Optional.of(lock));
        when(memory.load(KEY)).thenReturn(List.of(
                ChatMessage.user("Me fala do pedido 12 e do manual"),
                ChatMessage.assistant("Ok")
        ));
        when(orderGateway.findDetailById(12)).thenReturn(Optional.of(Order.builder()
                .id(12)
                .status(OrderStatus.RECEIVED)
                .user(User.builder().name("Maria").lastName("Souza").build())
                .orderItems(List.of(OrderItem.builder().type("liquidificador").build()))
                .build()));

        AnaChatSession session = preparer.prepare("E a voltagem?", "kitchen");

        assertEquals(KEY, session.key());
        assertTrue(session.memoryAvailable());
        assertEquals(2, session.turn().history().size());
        assertTrue(session.turn().webSearch());
        assertTrue(session.turn().briefing().contains("Maria"));
        assertEquals("kitchen", session.turn().conversationId());
        assertFalse(session.turn().deadline().expired());
        verify(memory, times(1)).load(KEY);
    }

    @Test
    @DisplayName("blank conversation id falls back to the default conversation")
    void defaultConversation() {
        ready();
        ConversationKey key = new ConversationKey(7, ConversationKey.DEFAULT_ID);
        when(memory.tryLock(key, LOCK_TTL)).thenReturn(Optional.of(lock));
        when(memory.load(key)).thenReturn(List.of());

        assertEquals(ConversationKey.DEFAULT_ID, preparer.prepare("Oi", " ").conversationId());
    }

    @Test
    @DisplayName("a turn already running in the same conversation is rejected as busy")
    void busy() {
        ready();
        when(memory.tryLock(KEY, LOCK_TTL)).thenReturn(Optional.empty());

        assertThrows(ConversationBusyException.class, () -> preparer.prepare("Oi", "kitchen"));
        verify(memory, never()).load(any());
    }

    @Test
    @DisplayName("memory outage answers without history, lock or persistence")
    void degradedWhenMemoryDown() {
        ready();
        when(memory.tryLock(KEY, LOCK_TTL)).thenThrow(new ConversationMemoryUnavailableException(new IllegalStateException("redis")));

        AnaChatSession session = preparer.prepare("Oi", "kitchen");
        preparer.finish(session, AnaReply.completed("Olá"));

        assertFalse(session.memoryAvailable());
        assertNull(session.lock());
        assertTrue(session.turn().history().isEmpty());
        verify(memory, never()).append(any(), any(), any());
    }

    @Test
    @DisplayName("failed history read keeps the lock but skips persistence")
    void historyReadFails() {
        ready();
        when(memory.tryLock(KEY, LOCK_TTL)).thenReturn(Optional.of(lock));
        when(memory.load(KEY)).thenThrow(new ConversationMemoryUnavailableException(new IllegalStateException("redis")));

        AnaChatSession session = preparer.prepare("Oi", "kitchen");
        preparer.finish(session, AnaReply.completed("Olá"));

        assertFalse(session.memoryAvailable());
        verify(memory, never()).append(any(), any(), any());
        verify(lock).release();
    }

    @Test
    @DisplayName("completed replies are appended once and the lock is released")
    void finishCompleted() {
        AnaChatSession session = session(true);

        preparer.finish(session, AnaReply.completed("Tem 2."));

        verify(memory).append(KEY, ChatMessage.user("Oi"), ChatMessage.assistant("Tem 2."));
        verify(lock).release();
    }

    @Test
    @DisplayName("partial or missing replies are not stored")
    void finishPartial() {
        AnaChatSession session = session(true);

        preparer.finish(session, AnaReply.partial("Tem", "max_tokens"));
        preparer.finish(session, null);
        preparer.abandon(session);

        verify(memory, never()).append(any(), any(), any());
        verify(lock, times(3)).release();
    }

    @Test
    @DisplayName("a memory write failure does not fail the turn and lock release errors are swallowed")
    void finishSwallowsFailures() {
        AnaChatSession session = session(true);
        doThrow(new ConversationMemoryUnavailableException(new IllegalStateException("redis")))
                .when(memory).append(any(), any(), any());
        doThrow(new IllegalStateException("redis")).when(lock).release();

        preparer.finish(session, AnaReply.completed("Tem 2."));

        verify(lock).release();
    }

    @Test
    @DisplayName("an error while preparing releases the lock")
    void prepareFailureReleasesLock() {
        ready();
        when(memory.tryLock(KEY, LOCK_TTL)).thenReturn(Optional.of(lock));
        when(memory.load(KEY)).thenReturn(List.of());
        when(shopSnapshotLoader.load()).thenThrow(new IllegalStateException("db"));

        assertThrows(IllegalStateException.class, () -> preparer.prepare("Oi", "kitchen"));
        verify(lock).release();
    }

    @Test
    @DisplayName("missing Ana gateway is unavailable before touching memory")
    void missingGateway() {
        when(anaChatGateway.get()).thenReturn(null);

        assertThrows(AnaUnavailableException.class, () -> preparer.prepare("Oi", "kitchen"));
        verify(memory, never()).tryLock(any(), any());
    }

    @Test
    @DisplayName("the user message is stored before the model runs and the session carries its ids")
    void storesUserMessage() {
        ready();
        when(memory.tryLock(KEY, LOCK_TTL)).thenReturn(Optional.of(lock));
        when(memory.load(KEY)).thenReturn(List.of());

        AnaChatSession session = preparer.prepare("Oi", "kitchen");

        verify(conversations).appendUserMessage(KEY, "Oi", NOW);
        verify(listVersion).bump(7);
        assertEquals(55L, session.conversationPk());
        assertEquals(100L, session.userMessageId());
        verify(conversations, never()).messagesBefore(any(), any(), anyInt());
    }

    @Test
    @DisplayName("expired Redis memory is rebuilt from stored completed pairs and seeded back")
    void hydratesFromStoredHistory() {
        ready();
        stored(7);
        when(memory.tryLock(KEY, LOCK_TTL)).thenReturn(Optional.of(lock));
        when(memory.load(KEY)).thenReturn(List.of());
        when(conversations.messagesBefore(55L, 7, 20)).thenReturn(List.of(
                message(6, ChatMessageRole.ASSISTANT, "Parcial", AnaReplyState.PARTIAL),
                message(5, ChatMessageRole.USER, "Pergunta sem resposta completa"),
                message(4, ChatMessageRole.ASSISTANT, "Tem 2.", AnaReplyState.COMPLETED),
                message(3, ChatMessageRole.USER, "Quantos motores?"),
                message(2, ChatMessageRole.ASSISTANT, "Olá!", AnaReplyState.COMPLETED),
                message(1, ChatMessageRole.USER, "Oi")));

        AnaChatSession session = preparer.prepare("E fusíveis?", "kitchen");

        List<ChatMessage> expected = List.of(
                ChatMessage.user("Oi"), ChatMessage.assistant("Olá!"),
                ChatMessage.user("Quantos motores?"), ChatMessage.assistant("Tem 2."));
        assertEquals(expected, session.turn().history());
        verify(memory).seed(KEY, expected);
    }

    @Test
    @DisplayName("with Redis down the stored history is still used, without seeding")
    void storedHistoryWhenRedisDown() {
        ready();
        stored(3);
        when(memory.tryLock(KEY, LOCK_TTL)).thenThrow(new ConversationMemoryUnavailableException(new IllegalStateException("redis")));
        when(conversations.messagesBefore(55L, 3, 20)).thenReturn(List.of(
                message(2, ChatMessageRole.ASSISTANT, "Olá!", AnaReplyState.COMPLETED),
                message(1, ChatMessageRole.USER, "Oi")));

        AnaChatSession session = preparer.prepare("Tudo bem?", "kitchen");

        assertEquals(2, session.turn().history().size());
        verify(memory, never()).seed(any(), any());
    }

    @Test
    @DisplayName("finish stores the reply, bumps the list version and returns the stored id")
    void finishStoresReply() {
        AnaChatSession session = persistedSession();
        when(conversations.appendAssistantMessage(55L, "Tem 2.", AnaReplyState.COMPLETED, null, NOW))
                .thenReturn(new AppendedMessage(CONVERSATION, 101L, 2));

        assertEquals(101L, preparer.finish(session, AnaReply.completed("Tem 2.")));

        verify(listVersion).bump(7);
        verify(memory).append(KEY, ChatMessage.user("Oi"), ChatMessage.assistant("Tem 2."));
        verify(lock).release();
    }

    @Test
    @DisplayName("partial replies are stored with their reason but stay out of the Redis window")
    void finishStoresPartial() {
        AnaChatSession session = persistedSession();
        when(conversations.appendAssistantMessage(55L, "Tem", AnaReplyState.PARTIAL, "max_tokens", NOW))
                .thenReturn(new AppendedMessage(CONVERSATION, 102L, 2));

        assertEquals(102L, preparer.finish(session, AnaReply.partial("Tem", "max_tokens")));

        verify(memory, never()).append(any(), any(), any());
        verify(lock).release();
    }

    @Test
    @DisplayName("a failed reply write is logged, the Redis window still updates and the lock is released")
    void finishStoreFailure() {
        AnaChatSession session = persistedSession();
        when(conversations.appendAssistantMessage(eq(55L), any(), any(), any(), any()))
                .thenThrow(new IllegalStateException("db"));

        assertNull(preparer.finish(session, AnaReply.completed("Tem 2.")));

        verify(memory).append(KEY, ChatMessage.user("Oi"), ChatMessage.assistant("Tem 2."));
        verify(lock).release();
    }

    private void ready() {
        when(anaChatGateway.get()).thenReturn(gateway);
        when(currentUserIdPort.require()).thenReturn(7);
        lenient().when(shopSnapshotLoader.load()).thenReturn(ShopSnapshot.empty());
        lenient().when(conversations.appendUserMessage(any(), any(), any()))
                .thenReturn(new AppendedMessage(CONVERSATION, 100L, 1));
    }

    private void stored(int seq) {
        when(conversations.appendUserMessage(any(), any(), any()))
                .thenReturn(new AppendedMessage(CONVERSATION, 100L, seq));
    }

    private static StoredChatMessage message(int seq, ChatMessageRole role, String content) {
        return message(seq, role, content, AnaReplyState.COMPLETED);
    }

    private static StoredChatMessage message(int seq, ChatMessageRole role, String content, AnaReplyState state) {
        return new StoredChatMessage((long) seq, seq, role, content, state, null, NOW);
    }

    private AnaChatSession persistedSession() {
        return new AnaChatSession(
                KEY,
                new AnaTurnRequest("kitchen", "Oi", "b", List.of(), false, Deadline.after(Duration.ofSeconds(60))),
                lock,
                true,
                55L,
                100L
        );
    }

    private AnaChatSession session(boolean memoryAvailable) {
        return new AnaChatSession(
                KEY,
                new AnaTurnRequest("kitchen", "Oi", "b", List.of(), false, Deadline.after(Duration.ofSeconds(60))),
                lock,
                memoryAvailable
        );
    }
}
