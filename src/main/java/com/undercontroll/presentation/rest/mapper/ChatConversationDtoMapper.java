package com.undercontroll.presentation.rest.mapper;

import com.undercontroll.presentation.rest.response.chat.ChatMessageDto;
import com.undercontroll.presentation.rest.response.chat.ConversationMessagesDto;
import com.undercontroll.presentation.rest.response.chat.ConversationPageDto;
import com.undercontroll.presentation.rest.response.chat.ConversationSummaryDto;
import com.undercontroll.application.dto.chat.ConversationResult;
import com.undercontroll.application.dto.chat.ListConversationsResult;
import com.undercontroll.application.dto.chat.ChatMessagePageResult;
import com.undercontroll.application.dto.chat.ChatMessageResult;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ChatConversationDtoMapper {

    @Mapping(target = "conversationId", source = "publicId")
    ConversationSummaryDto toDto(ConversationResult conversation);

    ConversationPageDto toDto(ListConversationsResult page);

    ChatMessageDto toDto(ChatMessageResult message);

    default ConversationMessagesDto toDto(String conversationId, ChatMessagePageResult page) {
        return new ConversationMessagesDto(
                conversationId,
                page.items().stream().map(this::toDto).toList(),
                page.nextCursor()
        );
    }
}
