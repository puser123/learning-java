package com.learning.java.lld.lru;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.Function;

// Interface for eviction policy
interface EvictionPolicy<K> {
    void recordAccess(K key);
    void removeKey(K key);
    K evict();
}

// LRU Eviction Policy Implementation
class LRUEvictionPolicy<K> implements EvictionPolicy<K> {
    private final LinkedHashSet<K> accessOrder;

    public LRUEvictionPolicy() {
        this.accessOrder = new LinkedHashSet<>();
    }

    @Override
    public void recordAccess(K key) {
        accessOrder.remove(key); // Ensure uniqueness
        accessOrder.add(key);
    }

    @Override
    public void removeKey(K key) {
        accessOrder.remove(key);
    }

    @Override
    public K evict() {
        Iterator<K> iterator = accessOrder.iterator();
        if (iterator.hasNext()) {
            K key = iterator.next();
            iterator.remove();
            return key;
        }
        return null; // No key to evict
    }
}

// FIFO Eviction Policy Implementation
class FIFOEvictionPolicy<K> implements EvictionPolicy<K> {
    private final Queue<K> queue;

    public FIFOEvictionPolicy() {
        this.queue = new LinkedList<>();
    }

    @Override
    public void recordAccess(K key) {
        if (!queue.contains(key)) {
            queue.add(key);
        }
    }

    @Override
    public void removeKey(K key) {
        queue.remove(key);
    }

    @Override
    public K evict() {
        return queue.poll(); // Remove and return the oldest key
    }
}

// Cache implementation with configurable eviction policy
public class ConfigurableCache<K, V> {
    // Cache Entry class to hold key-value and metadata
    private static class CacheEntry<V> {
        V value;
        Instant lastAccessed;
        Instant created;

        CacheEntry(V value) {
            this.value = value;
            this.lastAccessed = Instant.now();
            this.created = Instant.now();
        }

        void updateLastAccessed() {
            this.lastAccessed = Instant.now();
        }
    }

    // Configuration options
    private final int maxSize;
    private final long ttlMillis;
    private final Function<K, V> backingStoreLoader;
    private final Map<K, CacheEntry<V>> cacheMap;
    private final EvictionPolicy<K> evictionPolicy;

    // Constructor
    public ConfigurableCache(int maxSize, long ttlMillis, Function<K, V> backingStoreLoader, EvictionPolicy<K> evictionPolicy) {
        this.maxSize = maxSize;
        this.ttlMillis = ttlMillis;
        this.backingStoreLoader = backingStoreLoader;
        this.cacheMap = new ConcurrentHashMap<>();
        this.evictionPolicy = evictionPolicy;
    }

    // Add a new key-value pair
    public synchronized void put(K key, V value) {
        if (cacheMap.size() >= maxSize) {
            K evictKey = evictionPolicy.evict();
            if (evictKey != null) {
                cacheMap.remove(evictKey);
            }
        }

        CacheEntry<V> entry = new CacheEntry<>(value);
        cacheMap.put(key, entry);
        evictionPolicy.recordAccess(key);
    }

    // Retrieve a value by key
    public synchronized V get(K key) {
        CacheEntry<V> entry = cacheMap.get(key);

        if (entry != null && !isExpired(entry)) {
            entry.updateLastAccessed();
            evictionPolicy.recordAccess(key);
            return entry.value;
        }

        // Load from backing store if missing or expired
        V value = backingStoreLoader.apply(key);
        if (value != null) {
            put(key, value);
        }

        return value;
    }

    // Remove an entry by key
    public synchronized void remove(K key) {
        cacheMap.remove(key);
        evictionPolicy.removeKey(key);
    }

    // Check if an entry is expired
    private boolean isExpired(CacheEntry<V> entry) {
        if (ttlMillis <= 0) return false;
        long ageMillis = Instant.now().toEpochMilli() - entry.lastAccessed.toEpochMilli();
        return ageMillis >= ttlMillis;
    }

    // Test cases
    public static void main(String[] args) {
        Function<String, String> backingStore = key -> {
            System.out.println("Fetching from backing store for key: " + key);
            return key.startsWith("key") ? "valueFromStore" : null;
        };

        // Example with LRU Eviction Policy
        EvictionPolicy<String> lruPolicy = new LRUEvictionPolicy<>();
        ConfigurableCache<String, String> lruCache = new ConfigurableCache<>(3, 5000, backingStore, lruPolicy);

        // Test Case 1: Add and Retrieve
        lruCache.put("key1", "value1");
        System.out.println("Get key1: " + lruCache.get("key1")); // Expected: value1

        // Test Case 2: Retrieve Non-existent Key
        System.out.println("Get keyX: " + lruCache.get("keyX")); // Expected: valueFromStore or null

        // Test Case 3: Eviction
        lruCache.put("key2", "value2");
        lruCache.put("key3", "value3");
        lruCache.put("key4", "value4"); // Should evict key1
        System.out.println("Get key1 after eviction: " + lruCache.get("key1")); // Expected: valueFromStore or null

        // Example with FIFO Eviction Policy
        EvictionPolicy<String> fifoPolicy = new FIFOEvictionPolicy<>();
        ConfigurableCache<String, String> fifoCache = new ConfigurableCache<>(2, 5000, backingStore, fifoPolicy);
        fifoCache.put("keyA", "valueA");
        fifoCache.put("keyB", "valueB");
        fifoCache.put("keyC", "valueC"); // Should evict keyA
        System.out.println("Get keyA after eviction: " + fifoCache.get("keyA")); // Expected: valueFromStore or null
    }
}

