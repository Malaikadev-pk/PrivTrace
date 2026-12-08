import com.privtrace.core.*;
import com.privtrace.ds.*;
import com.privtrace.privacy.*;
import java.util.*;

public class SelfTest {
    static void check(boolean c, String m) { if (!c) throw new AssertionError(m); System.out.println("ok  " + m); }
    public static void main(String[] a) {
        MaxHeap<Integer> h = new MaxHeap<>();
        for (int x : new int[]{5, 1, 9, 3, 7, 9, 2}) h.insert(x);
        check(h.sortedSnapshot().equals(List.of(9, 9, 7, 5, 3, 2, 1)), "heap sorted desc");
        check(h.extractMax() == 9 && h.size() == 6, "heap extractMax");

        BloomFilter bf = new BloomFilter(500, 0.01, "s");
        for (int i = 0; i < 500; i++) bf.add("TOK" + i);
        boolean noFalseNeg = true;
        for (int i = 0; i < 500; i++) noFalseNeg &= bf.mightContain("TOK" + i);
        check(noFalseNeg, "bloom has no false negatives");
        int fp = 0;
        for (int i = 0; i < 10000; i++) if (bf.mightContain("OTHER" + i)) fp++;
        check(fp < 300, "bloom false positives " + fp + "/10000 (m=" + bf.bitCount() + ", k=" + bf.hashCount() + ")");

        ProximityGraph g = new ProximityGraph();
        g.addContact("A", "B", 10); g.addContact("B", "A", 5);
        check(g.neighbors("A").get(0).minutes() == 15 && g.neighbors("B").get(0).minutes() == 15, "graph bidirectional + accumulates");
        check(g.edgeCount() == 1, "graph edgeCount");

        LaplaceMechanism dp = new LaplaceMechanism();
        double sum = 0; int n = 20000;
        for (int i = 0; i < n; i++) sum += dp.sample(2.0);
        check(Math.abs(sum / n) < 0.1, "laplace mean ~0");

        TracingEngine e = new TracingEngine();
        e.loadDemoData();
        check(e.checkExposure().size() >= 3, "engine finds the 3 demo exposures");
        List<ExposureAlert> al = e.alerts();
        boolean sorted = true;
        for (int i = 1; i < al.size(); i++) sorted &= al.get(i - 1).risk() >= al.get(i).risk();
        check(sorted, "alerts sorted by risk desc");
        try { e.recordContact("ali's phone", "10"); check(false, "should reject"); } catch (IllegalArgumentException ex) { check(true, "rejects real-name style input"); }
        try { e.recordContact("ID-TEST-1", "abc"); check(false, "should reject"); } catch (IllegalArgumentException ex) { check(true, "rejects bad duration"); }
        System.out.println("ALL PASSED");
    }
}
