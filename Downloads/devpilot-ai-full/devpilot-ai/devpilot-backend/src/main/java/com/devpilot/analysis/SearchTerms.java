package com.devpilot.analysis;

import java.util.*;
import java.util.stream.Collectors;

/** Turns a question into a safe PostgreSQL tsquery: only letters and digits survive. */
public final class SearchTerms {
    private static final Set<String> STOP = Set.of("the", "is", "are", "a", "an", "of", "to", "in", "how", "what",
            "where", "does", "do", "and", "or", "this", "that", "it", "for", "work", "works", "explain", "code");

    public static String toTsQuery(String question) {
        return Arrays.stream(question.split("[^A-Za-z0-9]+|(?<=[a-z])(?=[A-Z])"))
                .map(w -> w.toLowerCase(Locale.ROOT))
                .filter(w -> w.length() > 1 && !STOP.contains(w))
                .distinct().limit(20)
                .map(w -> w + ":*")
                .collect(Collectors.joining(" | "));
    }
}
