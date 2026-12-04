package com.undercontroll.application.usecase.chat;

import com.undercontroll.application.dto.chat.AnaChatSession;
import com.undercontroll.application.exception.AnaUnavailableException;
import com.undercontroll.application.port.in.chat.ChatStreamSink;
import com.undercontroll.application.port.in.chat.StreamChatMessageUseCase;
import com.undercontroll.application.port.out.AnaChatGateway;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class StreamChatMessageService implements StreamChatMessageUseCase {

    static final String GENERATING_PHASE = "generating";

    private final AnaTurnPreparer preparer;

    @Override
    public AnaChatSession prepare(String message, String conversationId) {
        AnaChatSession session = preparer.prepare(message, conversationId);
        log.info(
                "Ana chat stream requested userId={} conversationId={}",
                session.key().userId(),
                session.conversationId()
        );
        return session;
    }

    @Override
    public void stream(AnaChatSession session, ChatStreamSink sink) {
        AnaChatGateway llm;
        try {
            llm = preparer.gateway();
        } catch (AnaUnavailableException ex) {
            log.warn("Ana chat gateway is not available");
            preparer.abandon(session);
            sink.error(AnaUnavailableException.CODE, AnaUnavailableException.MESSAGE);
            return;
        }
        sink.start(session.conversationId(), session.userMessageId());
        sink.status(GENERATING_PHASE);
        llm.streamReply(session.turn(), new SessionRecordingSink(session, sink, preparer));
    }

}
