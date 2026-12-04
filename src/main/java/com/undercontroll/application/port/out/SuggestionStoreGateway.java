package com.undercontroll.application.port.out;

import java.util.List;
import java.util.Optional;

public interface SuggestionStoreGateway {

    Optional<List<String>> findByUserId(Integer userId);

    void save(Integer userId, List<String> suggestions);
}
