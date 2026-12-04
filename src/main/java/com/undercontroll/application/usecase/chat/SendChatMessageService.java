package com.undercontroll.application.usecase.chat;

import com.undercontroll.application.dto.chat.AnaChatSession;
import com.undercontroll.application.dto.chat.SendChatMessageCommand;
import com.undercontroll.application.dto.chat.SendChatMessageResult;
import com.undercontroll.application.port.in.chat.SendChatMessageUseCase;
import com.undercontroll.domain.model.chat.AnaReply;
import com.undercontroll.domain.model.time.ElapsedTime;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class SendChatMessageService implements SendChatMessageUseCase {

    private final AnaTurnPreparer preparer;

    @Override
    public SendChatMessageResult execute(SendChatMessageCommand input) {
        long started = System.nanoTime();
        AnaChatSession session = preparer.prepare(input.message(), input.conversationId());
        log.info("Ana chat requested userId={} conversationId={}", session.key().userId(), session.conversationId());
        AnaReply reply;
        try {
            reply = preparer.gateway().reply(session.turn());
        } catch (RuntimeException ex) {
            preparer.finish(session, null);
            throw ex;
        }
        Long assistantMessageId = preparer.finish(session, reply);
        log.info(
                "Ana chat completed userId={} conversationId={} state={} durationMs={}",
                session.key().userId(),
                session.conversationId(),
                reply.state(),
                ElapsedTime.millisSince(started)
        );
        return new SendChatMessageResult(session.conversationId(), reply, session.userMessageId(), assistantMessageId);
    }
}
