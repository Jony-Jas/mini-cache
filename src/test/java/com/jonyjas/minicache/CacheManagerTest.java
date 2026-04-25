package com.jonyjas.minicache;

import com.jonyjas.minicache.policy.EvictionPolicy;
import com.jonyjas.minicache.repository.CacheRepository;
import com.jonyjas.minicache.repository.InMemoryRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;

class CacheManagerTest {

    @Test
    void zeroCapacityCacheIgnoresWrites() {
        CacheRepository<String, String> cacheRepository = new InMemoryRepository<>(0);
        CacheManager<String, String> cacheManager = new CacheManager<>(EvictionPolicy.LRU, cacheRepository);

        cacheManager.put("A", "1");

        assertFalse(cacheManager.get("A").isPresent());
    }

    @Test
    void lfuUpdateIncreasesFrequencyInsteadOfResettingEntry() {
        CacheRepository<String, String> cacheRepository = new InMemoryRepository<>(2);
        CacheManager<String, String> cacheManager = new CacheManager<>(EvictionPolicy.LFU, cacheRepository);

        cacheManager.put("A", "1");
        cacheManager.put("B", "2");
        cacheManager.put("A", "1-updated");
        cacheManager.put("C", "3");

        assertTrue(cacheManager.get("A").isPresent());
        assertFalse(cacheManager.get("B").isPresent());
        assertTrue(cacheManager.get("C").isPresent());
    }

    @Test
    void expiredEntryIsRemovedOnGet() throws InterruptedException {
        CacheRepository<String, String> cacheRepository = new InMemoryRepository<>(2);
        try (CacheManager<String, String> cacheManager = new CacheManager<>(EvictionPolicy.LRU, cacheRepository)) {
            cacheManager.put("A", "1", 50);

            Thread.sleep(80);

            assertFalse(cacheManager.get("A").isPresent());
        }
    }

    @Test
    void ttlCleanupRemovesExpiredEntryInBackground() throws InterruptedException {
        CacheRepository<String, String> cacheRepository = new InMemoryRepository<>(2);
        try (CacheManager<String, String> cacheManager = new CacheManager<>(EvictionPolicy.LRU, cacheRepository)) {
            cacheManager.put("A", "1", 50);

            Thread.sleep(700);

            assertFalse(cacheRepository.contains("A"));
        }
    }

    @Test
    void putWithoutTtlClearsPreviousExpiration() throws InterruptedException {
        CacheRepository<String, String> cacheRepository = new InMemoryRepository<>(2);
        try (CacheManager<String, String> cacheManager = new CacheManager<>(EvictionPolicy.LRU, cacheRepository)) {
            cacheManager.put("A", "1", 50);
            cacheManager.put("A", "2");

            Thread.sleep(80);

            assertEquals("2", cacheManager.get("A").orElseThrow());
        }
    }
}
