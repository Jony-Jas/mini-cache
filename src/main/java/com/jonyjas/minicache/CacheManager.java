package com.jonyjas.minicache;

import com.jonyjas.minicache.policy.EvictionPolicy;
import com.jonyjas.minicache.policy.EvictionPolicyFactory;
import com.jonyjas.minicache.policy.IEvictionPolicy;
import com.jonyjas.minicache.repository.CacheRepository;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class CacheManager<K, V> implements AutoCloseable {

    private static final long TTL_EVICTOR_INTERVAL_MILLIS = 500;

    private final IEvictionPolicy<K, V> evictionPolicy;
    private final CacheRepository<K, V> cacheRepository;
    private final Object lock = new Object();
    private final Map<K, Long> expiryByKey = new HashMap<>();
    private final ScheduledExecutorService ttlEvictor = Executors.newSingleThreadScheduledExecutor();

    public CacheManager(EvictionPolicy policy, CacheRepository<K, V> cacheRepository) {
        this(EvictionPolicyFactory.createEvictionPolicy(policy), cacheRepository);
    }

    public CacheManager(IEvictionPolicy<K, V> evictionPolicy, CacheRepository<K, V> cacheRepository) {
        this.evictionPolicy = evictionPolicy;
        this.cacheRepository = cacheRepository;
        this.initiateTTLEvictor();
    }

    public Optional<V> get(K key) {
        synchronized (lock) {
            if (removeIfExpired(key)) {
                return Optional.empty();
            }

            Optional<V> value = Optional.ofNullable(cacheRepository.get(key));
            value.ifPresent(ignored -> evictionPolicy.onGet(key));
            return value;
        }
    }

    public void put(K key, V value) {
        put(key, value, null);
    }

    public void put(K key, V value, long ttlMillis) {
        put(key, value, Long.valueOf(ttlMillis));
    }

    private void put(K key, V value, Long ttlMillis) {
        synchronized (lock) {
            if (cacheRepository.capacity() == 0) {
                return;
            }

            evictExpiredKeys();
            removeIfExpired(key);

            if (ttlMillis != null && ttlMillis <= 0) {
                cacheRepository.remove(key);
                evictionPolicy.onRemove(key);
                expiryByKey.remove(key);
                return;
            }

            boolean exists = cacheRepository.contains(key);

            evictionPolicy
                    .selectEvictionKey(cacheRepository, key, value)
                    .ifPresent(evictKey -> {
                        cacheRepository.remove(evictKey);
                        evictionPolicy.onRemove(evictKey);
                    });

            cacheRepository.put(key, value);
            updateExpiry(key, ttlMillis);
            if (exists) {
                evictionPolicy.onUpdate(key);
                return;
            }

            evictionPolicy.onPut(key);
        }
    }

    private void initiateTTLEvictor() {
        ttlEvictor.scheduleAtFixedRate(() -> {
            synchronized (lock) {
                evictExpiredKeys();
            }
        }, TTL_EVICTOR_INTERVAL_MILLIS, TTL_EVICTOR_INTERVAL_MILLIS, TimeUnit.MILLISECONDS);
    }

    private void evictExpiredKeys() {
        long now = System.currentTimeMillis();
        Iterator<Map.Entry<K, Long>> iterator = expiryByKey.entrySet().iterator();

        while (iterator.hasNext()) {
            Map.Entry<K, Long> entry = iterator.next();
            if (entry.getValue() > now) {
                continue;
            }

            cacheRepository.remove(entry.getKey());
            evictionPolicy.onRemove(entry.getKey());
            iterator.remove();
        }
    }

    private boolean removeIfExpired(K key) {
        Long expiresAt = expiryByKey.get(key);
        if (expiresAt == null || expiresAt > System.currentTimeMillis()) {
            return false;
        }

        cacheRepository.remove(key);
        evictionPolicy.onRemove(key);
        expiryByKey.remove(key);
        return true;
    }

    private void updateExpiry(K key, Long ttlMillis) {
        if (ttlMillis == null) {
            expiryByKey.remove(key);
            return;
        }

        expiryByKey.put(key, System.currentTimeMillis() + ttlMillis);
    }

    @Override
    public void close() {
        ttlEvictor.shutdownNow();
    }
}
