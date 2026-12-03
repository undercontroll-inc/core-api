package com.undercontroll.application.usecase.chat;

import com.undercontroll.application.dto.chat.ListConversationMessagesCommand;
import com.undercontroll.application.dto.chat.ListConversationMessagesResult;
import com.undercontroll.application.port.in.chat.ListConversationMessagesUseCase;
import com.undercontroll.application.port.out.CurrentUserIdGateway;
import com.undercontroll.domain.exception.ConversationNotFoundException;
import com.undercontroll.domain.model.chat.ChatCursor;
import com.undercontroll.domain.model.chat.Conversation;
import com.undercontroll.domain.model.chat.MessagePage;
import com.undercontroll.domain.repository.ConversationRepository;
import java.util.ArrayList;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ListConversationMessagesService implements ListConversationMessagesUseCase {

    static final int DEFAULT_LIMIT = 50;

    private final CurrentUserIdGateway currentUserIdPort;
    private final ConversationRepository conversations;
    private final ConversationReadQuery readQuery;

    @Override
    public ListConversationMessagesResult execute(ListConversationMessagesCommand input) {
        int limit = ConversationRequests.limit(input.limit(), DEFAULT_LIMIT);

        Integer beforeSeq = ChatCursor.parseMessages(input.cursor());

        String id = ConversationRequests.id(input.conversationId());

        Conversation conversation = conversations.findActive(currentUserIdPort.require(), id)
                .orElseThrow(() -> new ConversationNotFoundException(id));

        MessagePage page = beforeSeq != null && beforeSeq > conversation.lastSeq() + 1
                ? new MessagePage(new ArrayList<>(), null)
                : readQuery.messages(conversation.id(), conversation.lastSeq(), beforeSeq, limit);

        String version = conversation.id() + "-" + conversation.lastSeq() + "-"
                + (beforeSeq == null ? "latest" : beforeSeq) + "-" + limit;

        return new ListConversationMessagesResult(conversation, page, version);
    }
}
