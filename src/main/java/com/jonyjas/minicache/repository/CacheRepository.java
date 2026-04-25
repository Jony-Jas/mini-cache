package com.jonyjas.minicache.repository;

public interface CacheRepository<K, V> {
    void put(K key, V value);

    V get(K key);

    void remove(K key);

    boolean contains(K key);

    int size();

    int capacity();
}
