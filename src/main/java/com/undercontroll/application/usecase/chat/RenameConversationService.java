package com.undercontroll.application.usecase.chat;

import com.undercontroll.application.dto.chat.RenameConversationCommand;
import com.undercontroll.application.port.in.chat.RenameConversationUseCase;
import com.undercontroll.application.port.out.ConversationListVersionGateway;
import com.undercontroll.application.port.out.CurrentUserIdGateway;
import com.undercontroll.domain.exception.ConversationNotFoundException;
import com.undercontroll.domain.exception.InvalidChatHistoryRequestException;
import com.undercontroll.domain.model.chat.Conversation;
import com.undercontroll.application.dto.chat.ConversationResult;
import com.undercontroll.domain.service.chat.ConversationTitles;
import com.undercontroll.domain.repository.ConversationRepository;
import java.time.Clock;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RenameConversationService implements RenameConversationUseCase {

    private final CurrentUserIdGateway currentUserIdPort;
    private final ConversationRepository conversations;
    private final ConversationListVersionGateway listVersion;
    private final Clock clock;

    @Override
    public ConversationResult execute(RenameConversationCommand input) {
        return ConversationResult.from(renameConversation(input));
    }

    Conversation renameConversation(RenameConversationCommand input) {
        String id = ConversationRequests.id(input.conversationId());
        String title = input.title() == null ? "" : input.title().strip().replaceAll("\\s+", " ");
        if (title.isEmpty() || title.length() > ConversationTitles.MAX_TITLE) {
            throw new InvalidChatHistoryRequestException("title",
                    "title must have between 1 and " + ConversationTitles.MAX_TITLE + " characters");
        }
        Integer userId = currentUserIdPort.require();
        Conversation renamed = conversations.rename(userId, id, title, clock.instant())
                .orElseThrow(() -> new ConversationNotFoundException(id));
        listVersion.bump(userId);
        return renamed;
    }
}
