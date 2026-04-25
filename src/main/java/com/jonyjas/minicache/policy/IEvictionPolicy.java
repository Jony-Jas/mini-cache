package com.jonyjas.minicache.policy;

import com.jonyjas.minicache.repository.CacheRepository;

import java.util.Collection;
import java.util.Collections;
import java.util.Optional;

public interface IEvictionPolicy<K, V> {

    void onGet(K key);

    void onPut(K key);

    void onUpdate(K key);

    void onRemove(K key);

    Optional<K> selectEvictionKey(CacheRepository<K, V> cacheRepository, K incomingKey, V incomingValue);

    default Collection<K> selectExpiredKeys(CacheRepository<K, V> cacheRepository) {
        return Collections.emptyList();
    }
}
