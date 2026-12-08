package campingserver;

import java.util.HashMap;
import java.util.Map;

public class Cache<K, V> {
    private final Map<K, V> items = new HashMap<>();

    public synchronized V get(K key) {
        return items.get(key);
    }

    public synchronized void put(K key, V value) {
        items.put(key, value);
    }

    public synchronized int size() {
        return items.size();
    }
}
