package com.privtrace.core;

import com.privtrace.ds.BloomFilter;
import com.privtrace.ds.MaxHeap;
import com.privtrace.ds.ProximityGraph;
import com.privtrace.privacy.LaplaceMechanism;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

/** Application logic. UI-free so the data structures can be tested on their own. */
public class TracingEngine {
    public static final int FILTER_CAPACITY = 500;
    private static final double FILTER_FPR = 0.01;
    private static final String SERVER_SALT = "privtrace-demo-salt";
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final ProximityGraph graph = new ProximityGraph();
    private final BloomFilter serverFilter = new BloomFilter(FILTER_CAPACITY, FILTER_FPR, SERVER_SALT);
    private final MaxHeap<ExposureAlert> alertHeap = new MaxHeap<>();
    private final LaplaceMechanism dp = new LaplaceMechanism();
    private final List<String> myIds = new ArrayList<>();
    /** Simulator-only ground truth (the health authority's private count). The server never holds this. */
    private final Set<String> groundTruth = new LinkedHashSet<>();
    private final List<Release> releases = new ArrayList<>();
    private final LinkedList<String> activity = new LinkedList<>();
    private final List<Runnable> listeners = new ArrayList<>();
    private boolean checked;

    public TracingEngine() {
        rotateId();
    }

    // ---------- observers ----------
    public void addListener(Runnable r) { listeners.add(r); }
    private void fire() { for (Runnable r : new ArrayList<>(listeners)) r.run(); }

    private void note(String msg) {
        activity.addFirst(LocalTime.now().format(TIME) + "   " + msg);
        while (activity.size() > 100) activity.removeLast();
    }

    // ---------- identity ----------
    public String currentId() { return myIds.get(myIds.size() - 1); }
    public boolean isMine(String id) { return myIds.contains(id); }

    public String rotateId() {
        String id = PseudonymGenerator.next();
        myIds.add(id);
        note("Rotated code name to " + id);
        fire();
        return id;
    }

    public static String normalize(String raw) {
        if (raw == null || raw.isBlank())
            throw new IllegalArgumentException("Enter a device code name (e.g. ID-EPH-BETA).");
        String id = raw.trim().toUpperCase(Locale.ROOT);
        if (!id.matches("[A-Z0-9][A-Z0-9-]{2,23}"))
            throw new IllegalArgumentException("Code names use letters, digits and dashes only (3-24 characters). No real names.");
        return id;
    }

    // ---------- contacts (Adjacency List graph) ----------
    public String recordContact(String rawDevice, String rawMinutes) {
        String other = normalize(rawDevice);
        int minutes;
        try {
            minutes = Integer.parseInt(rawMinutes == null ? "" : rawMinutes.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Duration must be a whole number of minutes.");
        }
        if (minutes < 1 || minutes > 1440)
            throw new IllegalArgumentException("Duration must be between 1 and 1440 minutes.");
        if (isMine(other)) throw new IllegalArgumentException("That is your own code name.");
        graph.addContact(currentId(), other, minutes);
        note("Recorded contact with " + other + " (" + minutes + " min)");
        fire();
        return other;
    }

    public List<ContactRow> contactRows() {
        Map<String, Integer> totals = new HashMap<>();
        for (String me : myIds)
            for (ProximityGraph.Edge e : graph.neighbors(me)) totals.merge(e.to(), e.minutes(), Integer::sum);
        return totals.entrySet().stream()
                .map(en -> new ContactRow(en.getKey(), en.getValue()))
                .sorted(Comparator.comparingInt(ContactRow::minutes).reversed())
                .toList();
    }

    public String adjacencyText() {
        if (graph.nodeCount() == 0) return "(empty graph)";
        StringBuilder sb = new StringBuilder();
        for (String node : graph.nodes()) {
            sb.append(node).append("  ->  [")
              .append(graph.neighbors(node).stream()
                      .map(e -> e.to() + " (" + e.minutes() + "m)")
                      .collect(Collectors.joining(", ")))
              .append("]\n");
        }
        return sb.toString();
    }

    // ---------- server side: Bloom filter ----------
    public boolean reportPositive(String raw) {
        String id = normalize(raw);
        boolean added = groundTruth.add(id);
        if (added) {
            serverFilter.add(id);
            note("Positive token hashed into the server Bloom filter");
        }
        fire();
        return added;
    }

    public int reportSelfPositive() {
        int n = 0;
        for (String id : myIds) {
            if (groundTruth.add(id)) {
                serverFilter.add(id);
                n++;
            }
        }
        note("Reported own tokens as positive (" + n + " code names)");
        fire();
        return n;
    }

    public void simulateCommunityCases(int n) {
        for (int i = 0; i < n; i++) {
            String id = PseudonymGenerator.next();
            if (groundTruth.add(id)) serverFilter.add(id);
        }
        note("Simulated " + n + " community cases");
        fire();
    }

    public boolean probe(String raw) { return serverFilter.mightContain(normalize(raw)); }
    public boolean isFlagged(String id) { return serverFilter.mightContain(id); }

    // ---------- exposure check (Max-Heap) ----------
    public List<ExposureAlert> checkExposure() {
        alertHeap.clear();
        for (ContactRow c : contactRows()) {
            if (serverFilter.mightContain(c.id())) alertHeap.insert(ExposureAlert.of(c.id(), c.minutes()));
        }
        checked = true;
        note("Exposure check finished: " + alertHeap.size() + " alert(s)");
        fire();
        return alerts();
    }

    public List<ExposureAlert> alerts() { return alertHeap.sortedSnapshot(); }
    public boolean hasChecked() { return checked; }
    public int alertCount() { return alertHeap.size(); }

    public String heapLevelOrder() {
        if (alertHeap.isEmpty()) return "(empty)";
        return alertHeap.asList().stream()
                .map(a -> String.format("%.1f", a.risk()))
                .collect(Collectors.joining("  |  "));
    }

    // ---------- differential privacy ----------
    public Release publishReport(double epsilon) {
        long real = groundTruth.size();
        long noisy = dp.privatize(real, epsilon);
        Release r = new Release(releases.size() + 1, real, noisy, epsilon);
        releases.add(r);
        note(String.format("Published public report #%d (epsilon = %.2f)", r.index(), epsilon));
        fire();
        return r;
    }

    public Release latestRelease() { return releases.isEmpty() ? null : releases.get(releases.size() - 1); }
    public List<Release> releases() { return Collections.unmodifiableList(releases); }
    public double epsilonSpent() { return dp.epsilonSpent(); }
    public double expectedError(double epsilon) { return dp.expectedError(epsilon); }
    public int trueCount() { return groundTruth.size(); }

    // ---------- demo / reset ----------
    public void loadDemoData() {
        List<String> demo = new ArrayList<>();
        ThreadLocalRandom rnd = ThreadLocalRandom.current();
        for (int i = 0; i < 8; i++) {
            String other = PseudonymGenerator.next();
            demo.add(other);
            graph.addContact(currentId(), other, 3 + rnd.nextInt(58));
        }
        for (int i = 0; i < 3; i++) {
            String id = demo.get(i);
            if (groundTruth.add(id)) serverFilter.add(id);
        }
        for (int i = 0; i < 20; i++) {
            String id = PseudonymGenerator.next();
            if (groundTruth.add(id)) serverFilter.add(id);
        }
        note("Loaded demo data: 8 contacts, 23 positive cases");
        fire();
    }

    public void resetAll() {
        graph.clear();
        serverFilter.clear();
        alertHeap.clear();
        groundTruth.clear();
        releases.clear();
        myIds.clear();
        activity.clear();
        dp.resetBudget();
        checked = false;
        rotateId();
        note("Simulator reset");
        fire();
    }

    // ---------- accessors for views ----------
    public ProximityGraph graph() { return graph; }
    public BloomFilter filter() { return serverFilter; }
    public List<String> activity() { return Collections.unmodifiableList(activity); }
}
