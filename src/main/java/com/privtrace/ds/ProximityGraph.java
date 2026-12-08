package com.privtrace.ds;

import java.util.*;

/** Decentralized proximity graph stored as an Adjacency List (device -> list of edges). */
public class ProximityGraph {

    public static final class Edge {
        private final String to;
        private int minutes;

        Edge(String to, int minutes) {
            this.to = to;
            this.minutes = minutes;
        }

        public String to() { return to; }
        public int minutes() { return minutes; }
    }

    private final Map<String, List<Edge>> adj = new LinkedHashMap<>();

    /** Records a bidirectional contact. Only relative duration is stored, never a location. */
    public void addContact(String a, String b, int minutes) {
        if (a.equals(b)) throw new IllegalArgumentException("A device cannot meet itself.");
        if (minutes <= 0) throw new IllegalArgumentException("Duration must be positive.");
        link(a, b, minutes);
        link(b, a, minutes);
    }

    private void link(String from, String to, int minutes) {
        List<Edge> list = adj.computeIfAbsent(from, k -> new ArrayList<>());
        for (Edge e : list) {
            if (e.to.equals(to)) {
                e.minutes += minutes;
                return;
            }
        }
        list.add(new Edge(to, minutes));
    }

    public List<Edge> neighbors(String id) {
        return Collections.unmodifiableList(adj.getOrDefault(id, List.of()));
    }

    public Set<String> nodes() { return Collections.unmodifiableSet(adj.keySet()); }

    public int nodeCount() { return adj.size(); }

    public int edgeCount() {
        int sum = 0;
        for (List<Edge> l : adj.values()) sum += l.size();
        return sum / 2;
    }

    public void clear() { adj.clear(); }
}
