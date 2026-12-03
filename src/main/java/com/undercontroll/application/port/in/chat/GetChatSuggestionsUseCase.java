package com.undercontroll.application.port.in.chat;

import java.util.List;

public interface GetChatSuggestionsUseCase {
    List<String> execute(boolean refresh);
}
