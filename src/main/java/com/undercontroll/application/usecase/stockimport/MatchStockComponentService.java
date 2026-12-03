package com.undercontroll.application.usecase.stockimport;

import com.undercontroll.domain.model.stockimport.StockImportMatchType;
import com.undercontroll.domain.repository.ComponentAliasRepository;
import com.undercontroll.domain.repository.ComponentPartRepository;
import com.undercontroll.domain.model.ComponentPart;
import com.undercontroll.domain.model.stockimport.ComponentMatch;
import com.undercontroll.domain.model.stockimport.MatchCandidate;
import com.undercontroll.domain.support.Texts;
import com.undercontroll.domain.service.stockimport.ComponentMatcher;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import com.undercontroll.domain.model.stockimport.StockImportKeys;

@Service
@RequiredArgsConstructor
public class MatchStockComponentService {

    private static final int SEARCH_TOKENS = 3;
    private static final int SEARCH_LIMIT = 20;

    private final ComponentPartRepository componentGateway;
    private final ComponentAliasRepository componentAliasGateway;

    public ComponentMatch match(String supplierKey, String supplierCode, String description) {
        Optional<ComponentPart> aliased = alias(supplierKey, supplierCode, description);
        List<MatchCandidate> candidates = candidates(description);
        return ComponentMatcher.select(aliased, candidates);
    }

    private Optional<ComponentPart> alias(String supplierKey, String supplierCode, String description) {
        if (supplierKey == null) {
            return Optional.empty();
        }
        List<String> productKeys = new ArrayList<>();
        StockImportKeys.productKey(supplierCode, description).ifPresent(productKeys::add);
        StockImportKeys.productKey(null, description).filter(key -> !productKeys.contains(key)).ifPresent(productKeys::add);
        for (String productKey : productKeys) {
            Optional<ComponentPart> component = componentAliasGateway.find(supplierKey, productKey)
                    .flatMap(componentGateway::findById);
            if (component.isPresent()) {
                return component;
            }
        }
        return Optional.empty();
    }

    List<MatchCandidate> candidates(String description) {
        List<String> tokens = ComponentMatcher.tokens(description);
        if (tokens.isEmpty()) {
            return List.of();
        }
        Map<Integer, ComponentPart> pool = new LinkedHashMap<>();
        tokens.stream()
                .filter(token -> token.length() >= 3)
                .sorted(Comparator.comparingInt(String::length).reversed())
                .limit(SEARCH_TOKENS)
                .forEach(token -> componentGateway.searchByName(token, SEARCH_LIMIT)
                        .forEach(component -> pool.putIfAbsent(component.getId(), component)));
        return ComponentMatcher.rank(tokens, pool.values());
    }
}
