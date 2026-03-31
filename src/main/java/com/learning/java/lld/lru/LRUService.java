package com.learning.java.lld.lru;

import java.util.*;

/**
 - In memory LRU cache.


 Data
 - key
 - value

 Cache
 - Map<String,Data> mp;

 interface CachingStrategy
 LRUCachingStrategy

 LRUCachingStrategy
 - Map<String, Data>
 - 3
 - 1, a
 - 2, c
 - 3, d
 - 3, d - {3,d}, {2,c} {1,a}
 - 4, f - {4,f}, {3,d}, {2, c}


 FIFOCachingStrategy
 -
 1,a
 - {1,a} { 2,c} { 3,d}
 {4,f} - {2,c}, {3,d} {4,f}


 - Doubly Linked List.  -  [] , [] , []

 interface CacheService<T,R>
 - (Strategy, int size)
 - put(T key, R value)
 - get(T key)

 **/



interface CachingStrategy {
    public void add(String key);
    public String getElementToRemove();
}

class LRUCachingStrategy implements CachingStrategy {
    Deque<String> list;

    public LRUCachingStrategy() {
        list = new LinkedList<>();
    }

    public void add(String key) {
        if(list.contains(key)) {
            reArrange(key);
        } else {
            list.offerFirst(key);
        }
    }

    private void reArrange(String key) {
        // Implementation
        list.remove(key);
        list.offerFirst(key);
    }

    public String getElementToRemove() {
        String key = list.pollLast();
        return key;
    }

}

interface CachingService {
    public void put(String key, String value);
    public String get(String key);
    public void printKeyValue();
}

class Data {
    String key;
    String value;

    public Data(String k, String v) {
        this.key = k;
        this.value = v;
    }
    public String getKey() {
        return key;
    }
    public String getValue() {
        return value;
    }
    public void updateValue(String value) {
        this.value = value;
    }
}

class CachingServiceImpl implements CachingService {
    Map<String, Data> keyMap;
    CachingStrategy strategy;
    int capacity;
    public CachingServiceImpl(CachingStrategy strategy, int capacity) {
        this.strategy = strategy;
        this.capacity = capacity;
        this.keyMap = new HashMap<>();
    }

    public void put(String key, String value) {

        if(keyMap.containsKey(key)) {
            Data data = keyMap.get(key);
            data.updateValue(value);
            this.strategy.add(key);
        } else {
            if(keyMap.size() >= capacity) {
                String elementToRemove = this.strategy.getElementToRemove();
                keyMap.remove(elementToRemove);
            }
            Data data = new Data(key, value);
            keyMap.put(key, data);
            this.strategy.add(key);
        }
    }
    public String get(String key) {
        if(keyMap.containsKey(key)) {
            this.strategy.add(key);
            return keyMap.get(key).getValue();
        }
        return null;
    }

    public void printKeyValue() {
        keyMap.entrySet()
                .stream().forEach(entryset -> {
                    System.out.print( "(" + entryset.getKey() + " " + entryset.getValue().getValue() + ") ");
                });
        System.out.println();
    }

}

public class LRUService {


    public static void main(String[] args) {
        CachingStrategy cachingStrategy = new LRUCachingStrategy();
        int capacity = 3;
        CachingService service = new CachingServiceImpl(cachingStrategy, capacity);
        service.put("1", "a");
        service.put("2", "b");
        service.put("3", "c");
        System.out.println("Get Key 3 :  Value : " + service.get("3"));
        service.put("4", "d");
        service.printKeyValue();
        service.get("2");

        service.printKeyValue();

    }
}
