package com.learning.java.lld.kvstore;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

/*
Node class holds the data.
 */
class KVStoreWithTransactionSupport {
    Map<String, String > cache;
    Map<String, String> transactionCache;
    AtomicBoolean  isTxnInProgress;

    KVStoreWithTransactionSupport() {
        this.cache = new HashMap<>();
        this.transactionCache = new HashMap<>();
        this.isTxnInProgress = new AtomicBoolean(false);
    }

    public String getKey(String key) {
        if(isTxnInProgress.get() && transactionCache.containsKey(key)) {
            return transactionCache.get(key);
        }
        return cache.get(key);
    }

    public void setKey(String key, String value) {
        if(isTxnInProgress.get()) {
            this.transactionCache.put(key, value);
        } else {
            this.cache.put(key, value);
        }
    }

    public void removeKey(String key) {
        if(isTxnInProgress.get()) {
            this.transactionCache.remove(key);
        } else {
            this.cache.remove(key);
        }
    }

    public void beginTxn() {
        if(!isTxnInProgress.get()) {
            this.isTxnInProgress.set(true);
            this.transactionCache = new HashMap<>();
        }
    }

    public void commitTxn() {
        if(isTxnInProgress.get()) {
            cache.putAll(transactionCache);
            transactionCache.clear();
            isTxnInProgress.set(false);
        }
    }

    public void rollbackTxn() {
        if (isTxnInProgress.get()) {
            transactionCache.clear();
        }
    }
}

/**
 * Solution to use consistent hashing and distributed node
 */
// This class will be responsible to map a key to a node or place a node in the ring.
class ConsistentHashRing {
    private final SortedMap<Integer, Node> ring = new TreeMap<>();
    private final int virtualNodes; // Number of virtual nodes per real node

    public ConsistentHashRing(int virtualNodes) {
        this.virtualNodes = virtualNodes;
    }

    // Hash function
    private int hash(String key) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] hashBytes = md.digest(key.getBytes());
            return Math.abs(Arrays.hashCode(hashBytes));
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Hashing algorithm not found", e);
        }
    }

    // Add a node to the ring with virtual nodes
    public void addNode(Node node) {
        for (int i = 0; i < virtualNodes; i++) {
            String virtualNodeName = node.toString() + "#" + i;
            int hash = hash(virtualNodeName);
            ring.put(hash, node);
        }
    }

    // Remove a node and its virtual nodes from the ring
    public void removeNode(Node node) {
        for (int i = 0; i < virtualNodes; i++) {
            String virtualNodeName = node.toString() + "#" + i;
            int hash = hash(virtualNodeName);
            ring.remove(hash);
        }
    }

    // Find the node responsible for a given key
    public Node getNode(String key) {
        if (ring.isEmpty()) {
            return null;
        }

        int keyHash = hash(key);
        // Find the first node hash greater than or equal to the key hash
        SortedMap<Integer, Node> tailMap = ring.tailMap(keyHash);
        int nodeHash = tailMap.isEmpty() ? ring.firstKey() : tailMap.firstKey();
        return ring.get(nodeHash);
    }
}

class Node {
    private final ConcurrentHashMap<String, String> store;

    public Node() {
        this.store = new ConcurrentHashMap<>();
    }

    public void set(String key, String value) {
        store.put(key, value);
    }

    public String get(String key) {
        return store.get(key);
    }

    public void delete(String key) {
        store.remove(key);
    }
}

class ConsistentHashCoordinator {
    private final ConsistentHashRing hashRing;

    public ConsistentHashCoordinator(int virtualNodes) {
        this.hashRing = new ConsistentHashRing(virtualNodes);
    }

    public void addNode(Node node) {
        hashRing.addNode(node);
    }

    public void removeNode(Node node) {
        hashRing.removeNode(node);
    }

    public void set(String key, String value) {
        Node node = hashRing.getNode(key);
        if (node != null) {
            node.set(key, value);
        }
    }

    public String get(String key) {
        Node node = hashRing.getNode(key);
        return node != null ? node.get(key) : null;
    }

    public void delete(String key) {
        Node node = hashRing.getNode(key);
        if (node != null) {
            node.delete(key);
        }
    }
}

public class DistributedKVStore {
    public static void main(String[] args) {
        KVStoreWithTransactionSupport transactionSupport = new KVStoreWithTransactionSupport();
        transactionSupport.beginTxn();
        transactionSupport.setKey("a", "abc");
        transactionSupport.setKey("b", "ba");
        transactionSupport.commitTxn();
        System.out.println(transactionSupport.getKey("a"));
    }
}
