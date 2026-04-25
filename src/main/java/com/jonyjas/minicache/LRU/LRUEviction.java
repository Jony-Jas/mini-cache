package com.jonyjas.minicache.LRU;

import com.jonyjas.minicache.policy.IEvictionPolicy;
import com.jonyjas.minicache.repository.CacheRepository;

import java.util.LinkedList;
import java.util.Optional;

public class LRUEviction<K, V> implements IEvictionPolicy<K, V> {
    private final LinkedList<K> list = new LinkedList<>();

    @Override
    public void onGet(K key) {
        touch(key);
    }

    @Override
    public void onPut(K key) {
        touch(key);
    }

    @Override
    public void onUpdate(K key) {
        touch(key);
    }

    @Override
    public void onRemove(K key) {
        list.remove(key);
    }

    @Override
    public Optional<K> selectEvictionKey(CacheRepository<K, V> cacheRepository, K incomingKey, V incomingValue) {
        if (cacheRepository.contains(incomingKey)
                || cacheRepository.capacity() == 0
                || cacheRepository.size() < cacheRepository.capacity()) {
            return Optional.empty();
        }

        if (list.isEmpty()) {
            throw new IllegalStateException("LRU state is empty while eviction is required");
        }

        return Optional.of(list.getLast());
    }

    private void touch(K key) {
        list.remove(key);
        list.addFirst(key);
    }
}
