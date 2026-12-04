package com.undercontroll.application.usecase.chat;

import com.undercontroll.application.dto.chat.ListConversationMessagesCommand;
import com.undercontroll.application.dto.chat.ListConversationMessagesResult;
import com.undercontroll.application.dto.chat.ListConversationsCommand;
import com.undercontroll.application.dto.chat.RenameConversationCommand;
import com.undercontroll.application.exception.ConversationMemoryUnavailableException;
import com.undercontroll.application.port.out.ConversationMemoryGateway;
import com.undercontroll.application.port.out.ConversationListVersionGateway;
import com.undercontroll.application.port.out.CurrentUserIdGateway;
import com.undercontroll.domain.exception.ConversationNotFoundException;
import com.undercontroll.domain.exception.InvalidChatHistoryRequestException;
import com.undercontroll.domain.model.chat.ChatCursor;
import com.undercontroll.domain.model.chat.Conversation;
import com.undercontroll.domain.model.chat.ConversationKey;
import com.undercontroll.domain.model.chat.ConversationPage;
import com.undercontroll.domain.model.chat.MessagePage;
import com.undercontroll.domain.model.chat.TitleSource;
import com.undercontroll.domain.repository.ConversationRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class ConversationHistoryUseCasesTest {

    private static final Instant NOW = Instant.parse("2026-11-07T12:00:00Z");
    private static final Clock CLOCK = Clock.fixed(NOW, ZoneOffset.UTC);
    private static final Conversation CONVERSATION = new Conversation(
            9L, 7, "kitchen", "Oi", TitleSource.AUTO, "Oi", 4, 4, NOW, NOW, NOW);

    private final CurrentUserIdGateway user = () -> 7;
    private ConversationRepository conversations;
    private ConversationListVersionGateway listVersion;
    private ConversationReadQuery readQuery;
    private ConversationMemoryGateway memory;

    @BeforeEach
    void setUp() {
        conversations = mock(ConversationRepository.class);
        listVersion = mock(ConversationListVersionGateway.class);
        readQuery = mock(ConversationReadQuery.class);
        memory = mock(ConversationMemoryGateway.class);
    }

    @Test
    @DisplayName("list reads through the versioned query and validates limit and cursor")
    void list() {
        ListConversationsService list = new ListConversationsService(user, listVersion, readQuery);
        ConversationPage page = new ConversationPage(new ArrayList<>(), null);
        when(listVersion.current(7)).thenReturn(3L);
        when(readQuery.conversations(7, 3L, null, 20)).thenReturn(page);

        assertSame(page, list.listConversations(new ListConversationsCommand(null, null)));
        assertThrows(InvalidChatHistoryRequestException.class, () -> list.execute(new ListConversationsCommand(null, 51)));
        assertThrows(InvalidChatHistoryRequestException.class, () -> list.execute(new ListConversationsCommand("nope", 10)));
    }

    @Test
    @DisplayName("messages check ownership on every read and expose a version for the ETag")
    void messages() {
        ListConversationMessagesService messages = new ListConversationMessagesService(user, conversations, readQuery);
        MessagePage page = new MessagePage(new ArrayList<>(), null);
        when(conversations.findActive(7, "kitchen")).thenReturn(Optional.of(CONVERSATION));
        when(readQuery.messages(9L, 4, null, 50)).thenReturn(page);
        when(readQuery.messages(9L, 4, 3, 10)).thenReturn(page);

        ListConversationMessagesResult latest = messages.execute(new ListConversationMessagesCommand("kitchen", null, null));
        ListConversationMessagesResult older = messages.execute(
                new ListConversationMessagesCommand("kitchen", ChatCursor.messages(3), 10));

        assertSame(page, latest.page());
        assertEquals("9-4-latest-50", latest.version());
        assertEquals("9-4-3-10", older.version());
        assertThrows(ConversationNotFoundException.class,
                () -> messages.execute(new ListConversationMessagesCommand("other", null, null)));
        assertThrows(ConversationNotFoundException.class,
                () -> messages.execute(new ListConversationMessagesCommand("bad id!", null, null)));
    }

    @Test
    @DisplayName("rename trims, validates and bumps the list version")
    void rename() {
        RenameConversationService rename = new RenameConversationService(user, conversations, listVersion, CLOCK);
        when(conversations.rename(7, "kitchen", "Estoque de motores", NOW)).thenReturn(Optional.of(CONVERSATION));

        assertSame(CONVERSATION, rename.renameConversation(new RenameConversationCommand("kitchen", "  Estoque   de motores ")));
        verify(listVersion).bump(7);
        assertThrows(InvalidChatHistoryRequestException.class,
                () -> rename.execute(new RenameConversationCommand("kitchen", " ")));
        assertThrows(InvalidChatHistoryRequestException.class,
                () -> rename.execute(new RenameConversationCommand("kitchen", "x".repeat(121))));
        assertThrows(ConversationNotFoundException.class,
                () -> rename.execute(new RenameConversationCommand("ghost", "x")));
    }

    @Test
    @DisplayName("delete is idempotent, clears Redis memory and survives a Redis outage")
    void delete() {
        DeleteConversationService delete = new DeleteConversationService(user, conversations, listVersion, memory, CLOCK);
        ConversationKey key = new ConversationKey(7, "kitchen");
        when(conversations.softDelete(7, "kitchen", NOW)).thenReturn(true);
        doThrow(new ConversationMemoryUnavailableException(new IllegalStateException("redis"))).when(memory).clear(key);

        delete.execute("kitchen");

        verify(listVersion).bump(7);
        verify(memory).clear(key);

    }

    @Test
    @DisplayName("deleting a missing or already deleted conversation does nothing")
    void deleteMissing() {
        DeleteConversationService delete = new DeleteConversationService(user, conversations, listVersion, memory, CLOCK);

        delete.execute("kitchen");

        verify(listVersion, never()).bump(any());
        verifyNoInteractions(memory);
    }

    @Test
    @DisplayName("get returns only active conversations of the current user")
    void get() {
        GetConversationService get = new GetConversationService(user, conversations);
        when(conversations.findActive(7, "kitchen")).thenReturn(Optional.of(CONVERSATION));

        assertSame(CONVERSATION, get.getConversation("kitchen"));
        assertThrows(ConversationNotFoundException.class, () -> get.execute("gone"));
        verifyNoInteractions(readQuery);
        verify(conversations, never()).list(any(), any(), org.mockito.ArgumentMatchers.anyInt());
    }
}
