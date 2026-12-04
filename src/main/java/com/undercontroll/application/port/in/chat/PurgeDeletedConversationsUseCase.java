package com.undercontroll.application.port.in.chat;

import java.time.Duration;

public interface PurgeDeletedConversationsUseCase {
    int execute(Duration retention);
}
