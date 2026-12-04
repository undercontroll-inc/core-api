package com.undercontroll.application.port.out;

import com.undercontroll.domain.model.chat.AnaReply;
import com.undercontroll.domain.model.chat.AnaTurnRequest;
import com.undercontroll.application.port.in.chat.ChatStreamSink;

public interface AnaChatGateway {

    AnaReply reply(AnaTurnRequest turn);

    void streamReply(AnaTurnRequest turn, ChatStreamSink sink);
}
