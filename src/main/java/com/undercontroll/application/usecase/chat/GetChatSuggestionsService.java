package com.undercontroll.application.usecase.chat;

import com.undercontroll.application.port.out.AnaSuggestionStore;
import com.undercontroll.application.port.out.CurrentUserIdPort;
import com.undercontroll.application.port.out.ShopSnapshotLoader;
import com.undercontroll.domain.model.chat.GroundedQuestionGenerator;
import com.undercontroll.application.port.in.chat.GetChatSuggestionsUseCase;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class GetChatSuggestionsService implements GetChatSuggestionsUseCase {

    private final AnaSuggestionStore anaSuggestionStore;
    private final ShopSnapshotLoader shopSnapshotLoader;
    private final CurrentUserIdPort currentUserIdPort;
    private final int suggestionCount;

    public GetChatSuggestionsService(
            AnaSuggestionStore anaSuggestionStore,
            ShopSnapshotLoader shopSnapshotLoader,
            CurrentUserIdPort currentUserIdPort,
            @Value("${undercontroll.ai.ana.suggestion-count:4}") int suggestionCount
    ) {
        this.anaSuggestionStore = anaSuggestionStore;
        this.shopSnapshotLoader = shopSnapshotLoader;
        this.currentUserIdPort = currentUserIdPort;
        this.suggestionCount = suggestionCount;
    }

    @Override
    public List<String> execute(boolean refresh) {
        Integer userId = currentUserIdPort.require();
        List<String> previous = anaSuggestionStore.findByUserId(userId).orElse(List.of());
        if (!refresh && !previous.isEmpty()) {
            return previous;
        }
        int count = Math.max(1, suggestionCount);
        List<String> suggestions = GroundedQuestionGenerator.groundedQuestions(
                shopSnapshotLoader.load(),
                refresh ? previous : List.of(),
                count
        );
        anaSuggestionStore.save(userId, suggestions);
        return suggestions;
    }
}
