package com.undercontroll.presentation.rest.response.chat;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class SendChatMessageResponseTest {
    @Test
    void partialReplyWithoutStoredMessagesIncludesNullIds() throws Exception {
        var response = new SendChatMessageResponse("thread", "partial reply", "partial", "max_tokens");
        var mapper = new ObjectMapper();
        assertThat(mapper.readTree(mapper.writeValueAsBytes(response))).isEqualTo(mapper.readTree("""
                {"conversationId":"thread","content":"partial reply","state":"partial","reason":"max_tokens",
                 "userMessageId":null,"assistantMessageId":null}
                """));
    }
}
