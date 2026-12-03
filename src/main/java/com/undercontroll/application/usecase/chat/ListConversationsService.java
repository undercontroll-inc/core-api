package com.undercontroll.application.usecase.chat;

import com.undercontroll.application.dto.chat.ListConversationsCommand;
import com.undercontroll.application.port.in.chat.ListConversationsUseCase;
import com.undercontroll.application.port.out.ConversationListVersionGateway;
import com.undercontroll.application.port.out.CurrentUserIdGateway;
import com.undercontroll.domain.model.chat.ChatCursor;
import com.undercontroll.domain.model.chat.ConversationPage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ListConversationsService implements ListConversationsUseCase {

    static final int DEFAULT_LIMIT = 20;

    private final CurrentUserIdGateway currentUserIdPort;
    private final ConversationListVersionGateway listVersion;
    private final ConversationReadQuery readQuery;

    @Override
    public ConversationPage execute(ListConversationsCommand input) {
        int limit = ConversationRequests.limit(input.limit(), DEFAULT_LIMIT);
        ChatCursor.parseConversations(input.cursor());
        Integer userId = currentUserIdPort.require();
        return readQuery.conversations(userId, listVersion.current(userId), input.cursor(), limit);
    }
}
