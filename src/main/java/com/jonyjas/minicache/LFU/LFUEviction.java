package com.jonyjas.minicache.LFU;

import com.jonyjas.minicache.policy.IEvictionPolicy;
import com.jonyjas.minicache.repository.CacheRepository;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Optional;

public class LFUEviction<K, V> implements IEvictionPolicy<K, V> {

    private final Map<K, Integer> keyToFreq = new HashMap<>();
    private final Map<Integer, LinkedHashSet<K>> freqToKeys = new HashMap<>();
    private int minFreq = 0;

    @Override
    public void onGet(K key) {
        if (!keyToFreq.containsKey(key)) {
            return;
        }

        incrementFrequency(key);
    }

    @Override
    public void onPut(K key) {
        keyToFreq.put(key, 1);
        freqToKeys.computeIfAbsent(1, ignored -> new LinkedHashSet<>()).add(key);
        minFreq = 1;
    }

    @Override
    public void onUpdate(K key) {
        onGet(key);
    }

    @Override
    public void onRemove(K key) {
        Integer freq = keyToFreq.remove(key);
        if (freq == null) {
            return;
        }

        LinkedHashSet<K> keys = freqToKeys.get(freq);
        if (keys == null) {
            return;
        }

        keys.remove(key);
        if (keys.isEmpty()) {
            freqToKeys.remove(freq);
            if (minFreq == freq) {
                minFreq = 0;
            }
        }
    }

    @Override
    public Optional<K> selectEvictionKey(CacheRepository<K, V> cacheRepository, K incomingKey, V incomingValue) {
        if (cacheRepository.contains(incomingKey)
                || cacheRepository.capacity() == 0
                || cacheRepository.size() < cacheRepository.capacity()) {
            return Optional.empty();
        }

        LinkedHashSet<K> keys = freqToKeys.get(minFreq);
        if (keys == null || keys.isEmpty()) {
            throw new IllegalStateException("Invalid LFU state");
        }

        return Optional.of(keys.iterator().next());
    }

    private void incrementFrequency(K key) {
        int freq = keyToFreq.get(key);
        LinkedHashSet<K> keys = freqToKeys.get(freq);
        keys.remove(key);

        if (keys.isEmpty()) {
            freqToKeys.remove(freq);
            if (minFreq == freq) {
                minFreq++;
            }
        }

        int newFreq = freq + 1;
        keyToFreq.put(key, newFreq);
        freqToKeys.computeIfAbsent(newFreq, ignored -> new LinkedHashSet<>()).add(key);
    }
}
