import java.util.*;

enum Policy {
    LRU, LFU
}

interface Cache {
    int get(int key);
    void put(int key, int value);
}

// ----------------- LRU CACHE -------------------
class LRUCache implements Cache {
    private final int capacity;
    private final Map<Integer, Node> map = new HashMap<>();
    private final DoublyList list = new DoublyList();

    static class Node {
        int key, value;
        Node prev, next;
        Node(int k, int v) { key = k; value = v; }
    }

    static class DoublyList {
        Node head = new Node(0, 0);
        Node tail = new Node(0, 0);

        DoublyList() {
            head.next = tail;
            tail.prev = head;
        }

        void add(Node n) {
            n.next = head.next;
            n.prev = head;
            head.next.prev = n;
            head.next = n;
        }

        void remove(Node n) {
            n.prev.next = n.next;
            n.next.prev = n.prev;
        }

        Node removeLast() {
            Node last = tail.prev;
            remove(last);
            return last;
        }
    }

    LRUCache(int c) { this.capacity = c; }

    public int get(int key) {
        if (!map.containsKey(key)) return -1;
        Node node = map.get(key);
        list.remove(node);
        list.add(node);
        return node.value;
    }

    public void put(int key, int value) {
        if (map.containsKey(key)) {
            Node n = map.get(key);
            n.value = value;
            list.remove(n);
            list.add(n);
            return;
        }
        if (map.size() == capacity) {
            Node last = list.removeLast();
            map.remove(last.key);
        }
        Node n = new Node(key, value);
        list.add(n);
        map.put(key, n);
    }
}

// ----------------- LFU CACHE -------------------
class LFUCache implements Cache {

    class Node {
        int key, value, freq = 1;
        Node prev, next;
        Node(int k, int v) { key = k; value = v; }
    }

    class DoublyList {
        Node head = new Node(0, 0);
        Node tail = new Node(0, 0);

        DoublyList() {
            head.next = tail;
            tail.prev = head;
        }

        void add(Node n) {
            n.next = head.next;
            n.prev = head;
            head.next.prev = n;
            head.next = n;
        }

        void remove(Node n) {
            n.prev.next = n.next;
            n.next.prev = n.prev;
        }

        boolean isEmpty() {
            return head.next == tail;
        }
    }

    private final int capacity;
    private int minFreq = 1;
    private Map<Integer, Node> map = new HashMap<>();
    private Map<Integer, DoublyList> freqMap = new HashMap<>();

    LFUCache(int c) { this.capacity = c; }

    public int get(int key) {
        if (!map.containsKey(key)) return -1;
        Node n = map.get(key);
        update(n);
        return n.value;
    }

    public void put(int key, int value) {
        if (capacity == 0) return;

        if (map.containsKey(key)) {
            Node n = map.get(key);
            n.value = value;
            update(n);
            return;
        }

        if (map.size() == capacity) {
            DoublyList list = freqMap.get(minFreq);
            Node evict = list.tail.prev;
            list.remove(evict);
            map.remove(evict.key);
        }

        Node n = new Node(key, value);
        map.put(key, n);
        minFreq = 1;

        freqMap.putIfAbsent(1, new DoublyList());
        freqMap.get(1).add(n);
    }

    private void update(Node n) {
        int oldFreq = n.freq;
        freqMap.get(oldFreq).remove(n);

        if (oldFreq == minFreq && freqMap.get(oldFreq).isEmpty()) {
            minFreq++;
        }

        n.freq++;
        freqMap.putIfAbsent(n.freq, new DoublyList());
        freqMap.get(n.freq).add(n);
    }
}

// ---------------- ADAPTIVE CACHE ----------------
class AdaptiveCache implements Cache {
    private Cache currentCache;
    private final int capacity;
    private Policy policy;

    AdaptiveCache(int cap, Policy p) {
        capacity = cap;
        policy = p;
        switchCache(p);
    }

    private void switchCache(Policy p) {
        if (p == Policy.LRU) currentCache = new LRUCache(capacity);
        else currentCache = new LFUCache(capacity);
    }

    public void setPolicy(Policy p) {
        policy = p;
        switchCache(p);
    }

    public int getPolicyValue(int key) {
        return currentCache.get(key);
    }

    @Override
    public int get(int key) { return currentCache.get(key); }

    @Override
    public void put(int key, int value) { currentCache.put(key, value); }
}

// --------------- MAIN CLASS (must match filename) ----------------
public class Main {
    public static void main(String[] args) {
        AdaptiveCache cache = new AdaptiveCache(3, Policy.LRU);

        cache.put(1, 10);
        cache.put(2, 20);
        cache.put(3, 30);
        
        System.out.println("LRU get(1) = " + cache.get(1));

        cache.setPolicy(Policy.LFU);
        cache.put(4, 40);
        cache.put(5, 50);

        System.out.println("LFU get(4) = " + cache.get(4));
        System.out.println("LFU get(2) = " + cache.get(2));  // may be evicted
    }
}
