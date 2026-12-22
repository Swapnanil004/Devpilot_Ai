package com.devpilot.analysis;

import java.util.*;

/** Breadth-first search over reversed edges: who depends on the changed type, directly or indirectly. */
public final class Impact {
    public record Hit(String qualifiedName, int depth) { }

    public static List<Hit> of(String changed, Collection<JavaAnalyzer.Edge> edges, int maxDepth) {
        Map<String, List<String>> users = new HashMap<>();
        edges.forEach(e -> users.computeIfAbsent(e.target(), k -> new ArrayList<>()).add(e.source()));
        Map<String, Integer> depth = new LinkedHashMap<>(Map.of(changed, 0));
        Deque<String> queue = new ArrayDeque<>(List.of(changed));
        while (!queue.isEmpty()) {
            String current = queue.poll();
            if (depth.get(current) == maxDepth) continue;
            for (String user : users.getOrDefault(current, List.of())) {
                if (depth.putIfAbsent(user, depth.get(current) + 1) == null) queue.add(user);
            }
        }
        return depth.entrySet().stream().skip(1).map(e -> new Hit(e.getKey(), e.getValue())).toList();
    }
}
