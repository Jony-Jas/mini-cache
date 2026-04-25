package com.jonyjas.minicache.repository;

import java.util.Map;
import java.util.HashMap;

public class InMemoryRepository<K, V> implements CacheRepository<K, V> {

    private final Map<K, V> cache;
    private final int capacity;

    public InMemoryRepository(int capacity) {
        this.capacity = capacity;
        this.cache = new HashMap<>();
    }

    @Override
    public void put(K key, V value) {
        if (!cache.containsKey(key) && cache.size() >= capacity) {
            throw new IllegalStateException("Cache is full. Evict an item before adding a new one.");
        }
        cache.put(key, value);
    }

    @Override
    public V get(K key) {
        return cache.get(key);
    }

    @Override
    public void remove(K key) {
        cache.remove(key);
    }

    @Override
    public boolean contains(K key) {
        return cache.containsKey(key);
    }

    @Override
    public int size() {
        return cache.size();
    }

    @Override
    public int capacity() {
        return capacity;
    }
}
