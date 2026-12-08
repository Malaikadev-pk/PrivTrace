package com.privtrace.ds;

import java.util.*;

/** Array-based binary Max-Heap priority queue. */
public class MaxHeap<T extends Comparable<? super T>> {
    private final List<T> a = new ArrayList<>();

    public void insert(T item) {
        a.add(item);
        siftUp(a.size() - 1);
    }

    public T peek() {
        if (a.isEmpty()) throw new NoSuchElementException("Heap is empty");
        return a.get(0);
    }

    public T extractMax() {
        if (a.isEmpty()) throw new NoSuchElementException("Heap is empty");
        T top = a.get(0);
        T last = a.remove(a.size() - 1);
        if (!a.isEmpty()) {
            a.set(0, last);
            siftDown(0);
        }
        return top;
    }

    private void siftUp(int i) {
        while (i > 0) {
            int p = (i - 1) / 2;
            if (a.get(i).compareTo(a.get(p)) <= 0) break;
            Collections.swap(a, i, p);
            i = p;
        }
    }

    private void siftDown(int i) {
        int n = a.size();
        while (true) {
            int l = 2 * i + 1, r = l + 1, big = i;
            if (l < n && a.get(l).compareTo(a.get(big)) > 0) big = l;
            if (r < n && a.get(r).compareTo(a.get(big)) > 0) big = r;
            if (big == i) return;
            Collections.swap(a, i, big);
            i = big;
        }
    }

    /** Items from highest to lowest priority; the heap itself is left untouched. */
    public List<T> sortedSnapshot() {
        MaxHeap<T> copy = new MaxHeap<>();
        copy.a.addAll(a);
        List<T> out = new ArrayList<>(a.size());
        while (!copy.isEmpty()) out.add(copy.extractMax());
        return out;
    }

    /** Level-order view of the underlying array. */
    public List<T> asList() { return Collections.unmodifiableList(a); }

    public int size() { return a.size(); }
    public boolean isEmpty() { return a.isEmpty(); }
    public void clear() { a.clear(); }
}
