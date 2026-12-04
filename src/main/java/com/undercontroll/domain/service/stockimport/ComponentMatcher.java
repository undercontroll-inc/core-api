package com.undercontroll.domain.service.stockimport;

import com.undercontroll.domain.model.ComponentPart;
import com.undercontroll.domain.model.stockimport.ComponentMatch;
import com.undercontroll.domain.model.stockimport.MatchCandidate;
import com.undercontroll.domain.model.stockimport.StockImportMatchType;
import com.undercontroll.domain.service.text.TextNormalization;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public final class ComponentMatcher {

    private ComponentMatcher() {
    }

    static final double AUTO_MATCH_SCORE = 0.75;
    static final double MIN_CANDIDATE_SCORE = 0.3;
    static final int MAX_CANDIDATES = 3;
    static final Set<String> STOPWORDS = Set.of(
            "de", "da", "do", "das", "dos", "para", "com", "sem", "em", "e", "a", "o", "p", "c", "un", "pc", "pcs", "cx");

    public static ComponentMatch select(Optional<ComponentPart> aliased, List<MatchCandidate> candidates) {
        if (aliased.isPresent()) {
            ComponentPart component = aliased.get();
            List<MatchCandidate> merged = new ArrayList<>();
            merged.add(candidate(component, 1.0));
            candidates.stream()
                    .filter(candidate -> !candidate.componentId().equals(component.getId()))
                    .limit(MAX_CANDIDATES - 1)
                    .forEach(merged::add);
            return new ComponentMatch(StockImportMatchType.ALIAS, component.getId(), 1.0, merged);
        }
        if (!candidates.isEmpty() && candidates.getFirst().score() >= AUTO_MATCH_SCORE) {
            MatchCandidate best = candidates.getFirst();
            return new ComponentMatch(StockImportMatchType.FUZZY, best.componentId(), best.score(), candidates);
        }
        return ComponentMatch.none(candidates);
    }

    public static List<MatchCandidate> rank(List<String> tokens, Collection<ComponentPart> components) {
        return components.stream()
                .map(component -> candidate(component, score(tokens, componentTokens(component))))
                .filter(candidate -> candidate.score() >= MIN_CANDIDATE_SCORE)
                .sorted(Comparator.comparingDouble(MatchCandidate::score).reversed()
                        .thenComparing(MatchCandidate::componentId))
                .limit(MAX_CANDIDATES)
                .toList();
    }

    static double score(List<String> left, List<String> right) {
        if (left.isEmpty() || right.isEmpty()) {
            return 0.0;
        }
        double matchedLeft = left.stream().mapToDouble(token -> best(token, right)).sum();
        double matchedRight = right.stream().mapToDouble(token -> best(token, left)).sum();
        double score = (matchedLeft + matchedRight) / (left.size() + right.size());
        return Math.round(score * 100.0) / 100.0;
    }

    private static double best(String token, List<String> others) {
        double best = 0.0;
        for (String other : others) {
            best = Math.max(best, similarity(token, other));
            if (best == 1.0) {
                break;
            }
        }
        return best;
    }

    private static double similarity(String a, String b) {
        if (a.equals(b)) {
            return 1.0;
        }
        String shorter = a.length() <= b.length() ? a : b;
        String longer = shorter == a ? b : a;
        if (shorter.length() >= 4 && longer.startsWith(shorter)) {
            return 0.8;
        }
        return 0.0;
    }

    public static List<String> tokens(String value) {
        String normalized = TextNormalization.normalize(value);
        if (normalized.isEmpty()) {
            return List.of();
        }
        Set<String> tokens = new LinkedHashSet<>();
        for (String token : normalized.split(" ")) {
            if (!token.isEmpty() && !STOPWORDS.contains(token)) {
                tokens.add(token);
            }
        }
        return List.copyOf(tokens);
    }

    private static List<String> componentTokens(ComponentPart component) {
        List<String> tokens = new ArrayList<>(tokens(component.getName()));
        tokens(component.getBrand()).stream().filter(token -> !tokens.contains(token)).forEach(tokens::add);
        return tokens;
    }

    private static MatchCandidate candidate(ComponentPart component, double score) {
        return new MatchCandidate(component.getId(), component.getName(), component.getBrand(),
                component.getQuantity(), component.getPrice(), score);
    }
}
