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
import com.undercontroll.domain.model.chat.AnaReply;
import com.undercontroll.domain.model.chat.AnaTurnRequest;
import com.undercontroll.domain.service.chat.AnaWebSearchNeed;
import com.undercontroll.domain.model.chat.AppendedMessage;
import com.undercontroll.domain.model.chat.ChatMessage;
import com.undercontroll.domain.model.chat.ChatMessageRole;
import com.undercontroll.domain.model.chat.ConversationKey;
import com.undercontroll.domain.service.chat.ShopBriefingWriter;
import com.undercontroll.domain.model.chat.StoredChatMessage;
import com.undercontroll.domain.model.order.Order;
import com.undercontroll.domain.repository.ConversationRepository;
import com.undercontroll.domain.repository.OrderRepository;
import com.undercontroll.domain.model.time.Deadline;
import java.time.Clock;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;
import java.util.function.Supplier;

@Slf4j
public class AnaTurnPreparer {

    private final Supplier<AnaChatGateway> anaChatGateway;
    private final CurrentUserIdGateway currentUserIdPort;
    private final LoadShopSnapshotUseCase shopSnapshotLoader;
    private final OrderRepository orderGateway;
    private final ConversationMemoryGateway memory;
    private final ConversationRepository conversations;
    private final ConversationListVersionGateway listVersion;
    private final Clock clock;
    private final Duration lockTtl;
    private final Duration turnTimeout;
    private final int historyWindow;

    public AnaTurnPreparer(
            Supplier<AnaChatGateway> anaChatGateway,
            CurrentUserIdGateway currentUserIdPort,
            LoadShopSnapshotUseCase shopSnapshotLoader,
            OrderRepository orderGateway,
            ConversationMemoryGateway memory,
            ConversationRepository conversations,
            ConversationListVersionGateway listVersion,
            Clock clock,
            Duration lockTtl,
            Duration turnTimeout,
            int historyWindow
    ) {
        this.anaChatGateway = anaChatGateway;
        this.currentUserIdPort = currentUserIdPort;
        this.shopSnapshotLoader = shopSnapshotLoader;
        this.orderGateway = orderGateway;
        this.memory = memory;
        this.conversations = conversations;
        this.listVersion = listVersion;
        this.clock = clock;
        this.lockTtl = lockTtl;
        this.turnTimeout = turnTimeout;
        this.historyWindow = Math.max(2, historyWindow);
    }

    AnaChatGateway gateway() {
        AnaChatGateway llm = anaChatGateway.get();
        if (llm == null) {
            throw new AnaUnavailableException();
        }
        return llm;
    }

    AnaChatSession prepare(String message, String conversationId) {
        Deadline deadline = Deadline.after(turnTimeout);
        gateway();
        ConversationKey key = ConversationKey.of(currentUserIdPort.require(), conversationId);
        ConversationLock lock = lock(key);
        try {
            AppendedMessage appended = conversations.appendUserMessage(key, message, clock.instant());
            listVersion.bump(key.userId());
            boolean memoryAvailable = lock != null;
            List<ChatMessage> history = List.of();
            if (memoryAvailable) {
                try {
                    history = memory.load(key);
                } catch (ConversationMemoryUnavailableException ex) {
                    log.warn("Ana memory read failed, using stored history conversationId={}", key.conversationId());
                    memoryAvailable = false;
                }
            }
            if (history.isEmpty() && appended.seq() > 1) {
                history = storedHistory(appended);
                if (memoryAvailable && !history.isEmpty()) {
                    seed(key, history);
                }
            }
            List<String> texts = history.stream().map(ChatMessage::text).toList();
            String briefing = ShopBriefingWriter.chatBriefing(shopSnapshotLoader.load());
            List<Order> cited = ShopBriefingWriter.mentionedOrderIds(scope(message, texts)).stream()
                    .map(orderGateway::findDetailById)
                    .flatMap(Optional::stream)
                    .toList();
            briefing = ShopBriefingWriter.appendOrderDetails(briefing, cited);
            boolean webSearch = AnaWebSearchNeed.matchesConversation(message, texts);
            AnaTurnRequest turn = new AnaTurnRequest(key.conversationId(), message, briefing, history, webSearch, deadline);
            return new AnaChatSession(key, turn, lock, memoryAvailable, appended.conversation().id(), appended.messageId());
        } catch (RuntimeException ex) {
            release(lock);
            throw ex;
        }
    }

    Long finish(AnaChatSession session, AnaReply reply) {
        Long assistantMessageId = null;
        try {
            assistantMessageId = store(session, reply);
            if (reply != null && reply.isCompleted() && session.memoryAvailable()) {
                memory.append(
                        session.key(),
                        ChatMessage.user(session.turn().message()),
                        ChatMessage.assistant(reply.content())
                );
            }
        } catch (ConversationMemoryUnavailableException ex) {
            log.warn("Ana memory write failed conversationId={}", session.conversationId());
        } finally {
            release(session.lock());
        }
        return assistantMessageId;
    }

    void abandon(AnaChatSession session) {
        release(session.lock());
    }

    private Long store(AnaChatSession session, AnaReply reply) {
        if (reply == null || session.conversationPk() == null || reply.content() == null || reply.content().isBlank()) {
            return null;
        }
        try {
            AppendedMessage stored = conversations.appendAssistantMessage(
                    session.conversationPk(), reply.content(), reply.state(), reply.reason(), clock.instant());
            listVersion.bump(session.key().userId());
            return stored.messageId();
        } catch (RuntimeException ex) {
            log.error("Ana reply could not be stored conversationId={}", session.conversationId(), ex);
            return null;
        }
    }

    private List<ChatMessage> storedHistory(AppendedMessage appended) {
        List<StoredChatMessage> recent = conversations.messagesBefore(
                appended.conversation().id(), appended.seq(), historyWindow * 2);
        List<ChatMessage> history = new ArrayList<>();
        for (int i = recent.size() - 1; i >= 0; i--) {
            StoredChatMessage message = recent.get(i);
            if (message.role() == ChatMessageRole.ASSISTANT && message.completed()
                    && !history.isEmpty() && history.getLast().role() == ChatMessageRole.USER) {
                history.add(ChatMessage.assistant(message.content()));
            } else if (message.role() == ChatMessageRole.USER) {
                if (!history.isEmpty() && history.getLast().role() == ChatMessageRole.USER) {
                    history.removeLast();
                }
                history.add(ChatMessage.user(message.content()));
            }
        }
        if (!history.isEmpty() && history.getLast().role() == ChatMessageRole.USER) {
            history.removeLast();
        }
        int from = Math.max(0, history.size() - historyWindow);
        if (from % 2 == 1) {
            from++;
        }
        return List.copyOf(history.subList(from, history.size()));
    }

    private void seed(ConversationKey key, List<ChatMessage> history) {
        try {
            memory.seed(key, history);
        } catch (ConversationMemoryUnavailableException ex) {
            log.warn("Ana memory seed failed conversationId={}", key.conversationId());
        }
    }

    private ConversationLock lock(ConversationKey key) {
        try {
            return memory.tryLock(key, lockTtl).orElseThrow(ConversationBusyException::new);
        } catch (ConversationMemoryUnavailableException ex) {
            log.warn("Ana memory unavailable, answering in degraded mode conversationId={}", key.conversationId());
            return null;
        }
    }

    private static void release(ConversationLock lock) {
        if (lock == null) {
            return;
        }
        try {
            lock.release();
        } catch (RuntimeException ex) {
            log.warn("Ana conversation lock release failed cause={}", ex.toString());
        }
    }

    private static String scope(String current, List<String> history) {
        String message = current == null ? "" : current;
        if (history.isEmpty()) {
            return message;
        }
        return message + "\n" + String.join("\n", history);
    }
}
